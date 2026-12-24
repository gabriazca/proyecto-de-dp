import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Pruebas unitarias de la jerarquía ElectricBike y sus estrategias.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026
 */
public class ElectricBikeTest
{
    /** Compañía compartida por los objetos de prueba. */
    private EBCompany company;

    /** Bicicleta base utilizada en las pruebas generales. */
    private ElectricBike bike;

    /** Ubicación inicial de las bicicletas. */
    private Location location;

    /** Destino final de las bicicletas. */
    private Location targetLocation;

    /**
     * Prepara la compañía y una bicicleta base antes de cada prueba.
     */
    @Before
    public void setUp()
    {
        // Se limpia el singleton para aislar el estado de cada prueba.
        company = EBCompany.getInstance("EBBike Cáceres");
        company.reset();
        location = new Location(10, 10);
        targetLocation = new Location(12, 12);
        bike = new ElectricBike(company, location, targetLocation,
            "EBCC0", 30);
    }

    /**
     * Comprueba la inicialización de la clase base y los cuatro subtipos.
     */
    @Test
    public void testCreation()
    {
        // Se crean los cuatro subtipos para comprobar la jerarquía.
        ElectricBike priority = new PriorityEB(company, location,
            targetLocation, "EBCC1", 20);
        ElectricBike common = new CommonEB(company, location,
            targetLocation, "EBCC2", 38);
        ElectricBike urban = new UrbanEB(company, location,
            targetLocation, "EBCC3", 54);
        ElectricBike premium = new PremiumEB(company, location,
            targetLocation, "EBCC4", 68);

        assertEquals("EBCC0", bike.getIdBike());
        assertEquals(targetLocation, bike.getTargetLocation());
        assertEquals(-1, bike.getArrivingStep());
        assertEquals(0, bike.getChargesCount());
        assertEquals(0, bike.getWsCharged());
        assertEquals(0.0f, bike.getChargestCost(), 0.001f);
        assertNull(bike.getRechargingLocation());
        assertTrue(bike.getDocks().isEmpty());
        assertTrue(priority instanceof PriorityEB);
        assertTrue(common instanceof CommonEB);
        assertTrue(urban instanceof UrbanEB);
        assertTrue(premium instanceof PremiumEB);
    }

    /**
     * Comprueba si la batería permite llegar al destino final.
     */
    @Test
    public void testEnoughBattery()
    {
        // La distancia inicial es de dos pasos y requiere diez Wh.
        assertTrue(bike.enoughBattery());

        // Se cambia el destino por uno que requiere más energía.
        bike.setTargetLocation(new Location(20, 20));
        assertFalse(bike.enoughBattery());
    }


    /**
     * Comprueba el nombre en inglés del método de distancia de la bicicleta.
     */
    @Test
    public void testDistanceToTargetLocation()
    {
        assertEquals(2, bike.distanceToTargetLocation());
    }

    /**
     * Comprueba que se calcula una ruta con una parada de recarga.
     */
    @Test
    public void testCalculateRoute()
    {
        BikeStation station = new BikeStation("CC01", new Location(10, 11));
        station.anadirDock(new StandardDock("CC01_001", 40, 0.4f, company));
        company.addBikeStation(station);
        bike.setTargetLocation(new Location(20, 20));
        bike.setRechargingStrategy(new CommonRechargingStrategy());

        // Se calcula la ruta con la estación disponible.
        bike.calculateRoute();

        assertEquals(new Location(10, 11), bike.getRechargingLocation());
        assertEquals("10-10 , 10-11 , 20-20", bike.getStringRoute());
    }

    /**
     * Comprueba que CommonEB se recarga y actualiza sus métricas.
     */
    @Test
    public void testRecharge()
    {
        // Se prepara una estación con un StandardDock compatible.
        BikeStation station = new BikeStation("CC01", location);
        Dock dock = new StandardDock("CC01_001", 40, 0.4f, company);
        station.anadirDock(dock);
        company.addBikeStation(station);

        CommonEB common = new CommonEB(company, location,
            new Location(11, 11), "EBCC1", 30);
        common.setRechargingLocation(location);
        common.reduceBatteryLevel();
        common.reduceBatteryLevel();
        common.recharge();

        assertEquals(1, common.getChargesCount());
        assertEquals(10, common.getWsCharged());
        assertEquals(4.0f, common.getChargestCost(), 0.001f);
        assertTrue(dock.getBikesRecharged().contains(common));
        assertTrue(common.getDocks().contains(dock));
    }

    /**
     * Comprueba que cada subtipo notifica correctamente sus recargas.
     */
    @Test
    public void testRechargeNotificationForEverySubtype()
    {
        // Se crea una instancia de cada subtipo para verificar sus avisos.
        PriorityEB priority = new PriorityEB(company, location,
            new Location(11, 11), "EBCC1", 30);
        CommonEB common = new CommonEB(company, location,
            new Location(11, 11), "EBCC2", 30);
        UrbanEB urban = new UrbanEB(company, location,
            new Location(11, 11), "EBCC3", 30);
        PremiumEB premium = new PremiumEB(company, location,
            new Location(11, 11), "EBCC4", 30);

        verificarNotificacion(priority,
            new PriorityDock("CC01_001", 40, 0.4f, company));
        verificarNotificacion(common,
            new StandardDock("CC01_002", 40, 0.4f, company));
        verificarNotificacion(urban,
            new SolarDock("CC01_003", 40, 0.4f, company));
        verificarNotificacion(premium,
            new UltraFastDock("CC01_004", 40, 0.4f, company));
    }

    /**
     * Realiza una recarga y comprueba su registro en la compañía.
     *
     * @param eb bicicleta que va a recargar
     * @param dock dock compatible con la bicicleta
     */
    private void verificarNotificacion(ElectricBike eb, Dock dock)
    {
        // Se limpia el registro y se crea una estación con el dock indicado.
        company.reset();
        BikeStation station = new BikeStation("CC01", location);
        station.anadirDock(dock);
        company.addBikeStation(station);
        company.addElectricBike(eb);

        // La bicicleta llega a la estación con batería parcialmente consumida.
        eb.setLocation(location);
        eb.setRechargingLocation(location);
        eb.reduceBatteryLevel();
        eb.recharge();

        // PriorityEB no notifica a la compañía; los demás subtipos sí.
        if (eb instanceof PriorityEB) {
            assertFalse(company.getRechargeRegister().containsKey(dock));
        } else {
            assertTrue(company.getRechargeRegister().containsKey(dock));
            assertTrue(company.getRechargeRegister().get(dock).contains(eb));
        }
    }

    /**
     * Comprueba que una bicicleta aparece una sola vez por dock
     * en el registro interno de la compañía.
     */
    @Test
    public void testCompanyRegistersBikeOnlyOncePerDock()
    {
        Dock dock = new StandardDock("CC01_010", 40, 0.4f, company);
        company.notifyRecharge(dock, bike);
        company.notifyRecharge(dock, bike);

        assertEquals(1, company.getRechargeRegister().get(dock).size());
        assertSame(bike, company.getRechargeRegister().get(dock).get(0));
    }


    /**
     * Comprueba que Common minimiza la suma de los dos tramos de la ruta.
     */
    @Test
    public void testCommonStrategyMinimizesTotalRouteDistance()
    {
        Location origin = new Location(0, 0);
        Location destination = new Location(10, 10);
        CommonEB common = new CommonEB(company, origin, destination,
            "EBCC8", 45);

        // A está más cerca del destino, pero el recorrido total por B es menor.
        BikeStation stationA = new BikeStation("CC08", new Location(9, 8));
        stationA.anadirDock(new StandardDock("CC08_001", 40, 0.4f, company));
        BikeStation stationB = new BikeStation("CC09", new Location(5, 5));
        stationB.anadirDock(new StandardDock("CC09_001", 40, 0.4f, company));
        company.addBikeStation(stationA);
        company.addBikeStation(stationB);

        common.setRechargingStrategy(new CommonRechargingStrategy());
        common.calculateRoute();

        assertEquals(new Location(5, 5), common.getRechargingLocation());
    }

    /**
     * Comprueba que la bicicleta no avanza si no puede llegar a ningún destino.
     */
    @Test
    public void testBikeDoesNotMoveWithoutReachableRoute()
    {
        CommonEB stranded = new CommonEB(company, location,
            new Location(13, 13), "EBCC9", 10);
        stranded.setRechargingStrategy(new CommonRechargingStrategy());
        stranded.calculateRoute();

        stranded.act(0);

        assertEquals(location, stranded.getLocation());
        assertNull(stranded.getRechargingLocation());
    }

    /**
     * Comprueba que el historial de docks no se puede alterar externamente.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testDockHistoryIsUnmodifiable()
    {
        // La colección se expone como vista no modificable.
        bike.getDocks().clear();
    }

}
