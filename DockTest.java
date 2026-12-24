import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Pruebas unitarias de compatibilidad y coste de los distintos docks.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026
 */
public class DockTest
{
    /** Compañía compartida por los objetos de prueba. */
    private EBCompany company;

    /** Bicicleta Common para probar StandardDock. */
    private CommonEB commonBike;

    /** Bicicleta Priority para probar PriorityDock. */
    private PriorityEB priorityBike;

    /** Bicicleta Urban para probar SolarDock. */
    private UrbanEB urbanBike;

    /** Bicicleta Premium para probar UltraFastDock. */
    private PremiumEB premiumBike;

    /**
     * Prepara una compañía y las cuatro categorías de bicicleta.
     */
    @Before
    public void setUp()
    {
        // Se reinicia el singleton para evitar datos de otras pruebas.
        company = EBCompany.getInstance("EBBike Cáceres");
        company.reset();
        Location origin = new Location(10, 10);
        Location target = new Location(11, 11);

        commonBike = new CommonEB(company, origin, target, "EBCC0", 30);
        priorityBike = new PriorityEB(company, origin, target, "EBCC1", 30);
        urbanBike = new UrbanEB(company, origin, target, "EBCC2", 30);
        premiumBike = new PremiumEB(company, origin, target, "EBCC3", 30);
    }

    /**
     * Comprueba que recharge calcula el coste y registra la bicicleta.
     */
    @Test
    public void testRecharge()
    {
        Dock dock = new StandardDock("CC01_001", 40, 0.4f, company);

        // Se cargan diez Wh a la bicicleta Common.
        float cost = dock.recharge(commonBike, 10);

        assertEquals(4.0f, cost, 0.001f);
        assertTrue(dock.getBikesRecharged().contains(commonBike));
        assertEquals(1, dock.getNumerEVRecharged());
        assertFalse(dock.isFree());
        assertEquals(4.0f, dock.getAmountCollected(), 0.001f);
    }

    /**
     * Comprueba que StandardDock rechaza una bicicleta no compatible.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testRejectsIncompatibleBike()
    {
        // PriorityEB no está admitida por StandardDock.
        Dock dock = new StandardDock("CC01_001", 40, 0.4f, company);
        dock.recharge(priorityBike, 10);
    }

    /**
     * Comprueba el coste de recarga específico de cada tipo de dock.
     */
    @Test
    public void testChargingCostForEveryDockType()
    {
        Dock standard = new StandardDock("CC01_001", 40, 0.4f, company);
        Dock priority = new PriorityDock("CC01_002", 40, 0.4f, company);
        Dock solar = new SolarDock("CC01_003", 40, 0.4f, company);
        Dock ultraFast = new UltraFastDock("CC01_004", 40, 0.4f, company);

        // Cada dock recibe una bicicleta de la categoría que admite.
        assertEquals(4.0f, standard.recharge(commonBike, 10), 0.001f);
        assertEquals(4.0f, priority.recharge(priorityBike, 10), 0.001f);
        assertEquals(3.6f, solar.recharge(urbanBike, 10), 0.001f);
        assertEquals(4.4f, ultraFast.recharge(premiumBike, 10), 0.001f);
    }

    /**
     * Comprueba que una cantidad de energía negativa se rechaza.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testRejectsNegativeEnergy()
    {
        // La energía suministrada no puede ser negativa.
        Dock dock = new StandardDock("CC01_001", 40, 0.4f, company);
        dock.recharge(commonBike, -1);
    }
}
