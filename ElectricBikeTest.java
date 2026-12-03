import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Pruebas unitarias de la clase ElectricBike.
 *
 * @author DP Classes
 * @version 2026
 */
public class ElectricBikeTest
{
    // Fixtures: objetos necesarios para las pruebas.
    private EBCompany company;
    private ElectricBike bike;
    private Location location;
    private Location targetLocation;
    private BikeStation station;
    private Dock dock;

    /**
     * Prepara los objetos necesarios antes de cada prueba.
     */
    @Before
    public void setUp()
    {
        company = new EBCompany("EBBike Cáceres");

        location = new Location(10, 10);
        targetLocation = new Location(12, 12);

        bike = new ElectricBike(
            company, location, targetLocation, "EBCC0", 30
        );

        station = new BikeStation(
            "CC01", new Location(10, 11)
        );

        dock = new Dock("CC01_001", 40, 0.4f);

        station.anadirDock(dock);
        company.addBikeStation(station);
        company.addElectricBike(bike);
    }

    /**
     * Comprueba que una bicicleta se crea correctamente.
     */
    @Test
    public void testCreation()
    {
        assertEquals("EBCC0", bike.getIdBike());

        assertEquals(targetLocation, bike.getTargetLocation());

        assertEquals(-1, bike.getArrivingStep());

        assertEquals(0, bike.getChargesCount());

        assertEquals(0, bike.getWsCharged());

        assertEquals(0.0f, bike.getChargestCost(), 0.001f);

        assertNull(bike.getRechargingLocation());

        assertTrue(bike.getDocks().isEmpty());
    }

    /**
     * Comprueba si la bicicleta tiene batería suficiente
     * para llegar a su destino.
     */
    @Test
    public void testEnoughBattery()
    {
        // La distancia es 2 pasos y necesita 10 Wh.
        assertTrue(bike.enoughBattery());

        // Cambiamos el destino a uno más lejano.
        bike.setTargetLocation(new Location(20, 20));

        // Necesita 50 Wh y solamente tiene 30 Wh.
        assertFalse(bike.enoughBattery());
    }

    /**
     * Comprueba que se calcula correctamente la ruta
     * cuando necesita realizar una recarga.
     */
    @Test
    public void testCalculateRoute()
    {
        // Establecemos un destino que requiere más batería.
        bike.setTargetLocation(new Location(20, 20));

        // Calculamos la ruta.
        bike.calculateRoute();

        // La estación está a un paso de la ubicación inicial.
        assertEquals(
            new Location(10, 11),
            bike.getRechargingLocation()
        );

        // Comprobamos que la ruta incluye la estación de recarga.
        assertEquals(
            "10-10 , 10-11 , 20-20",
            bike.getStringRoute()
        );
    }

    /**
     * Comprueba que la bicicleta se recarga correctamente
     * y que se actualizan sus datos y los del dock.
     */
    @Test
    public void testRecharge()
    {
        // Dejamos 10 Wh en la batería.
        // La bicicleta tiene una capacidad de 30 Wh.
        // Como no existe un setter para la batería, consumimos
        // cuatro pasos de movimiento.
        bike.reduceBatteryLevel();
        bike.reduceBatteryLevel();
        bike.reduceBatteryLevel();
        bike.reduceBatteryLevel();

        // Establecemos la estación como ubicación de recarga.
        bike.setRechargingLocation(station.getLocation());

        // Realizamos la recarga.
        bike.recharge();

        // Comprobamos que se ha cargado la batería completa.
        // La capacidad es 30 Wh.
        assertEquals(1, bike.getChargesCount());

        // Se han cargado 20 Wh.
        assertEquals(20, bike.getWsCharged());

        // 20 Wh * 0.4 euros = 8 euros.
        assertEquals(8.0f, bike.getChargestCost(), 0.001f);

        // Comprobamos que el dock ha registrado la bicicleta.
        assertTrue(dock.getBikesRecharged().contains(bike));

        // Comprobamos que el dock ha recaudado 8 euros.
        assertTrue(dock.toString().contains("8.0€"));

        // Comprobamos que la bicicleta ha registrado el dock.
        assertTrue(bike.getDocks().contains(dock));
    }
}