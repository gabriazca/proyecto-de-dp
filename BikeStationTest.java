import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Pruebas unitarias de la gestión y selección de docks de BikeStation.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026
 */
public class BikeStationTest
{
    /** Compañía compartida por los objetos de prueba. */
    private EBCompany company;

    /** Estación utilizada como fixture principal. */
    private BikeStation station;

    /** Bicicleta Common utilizada para comprobar compatibilidad. */
    private CommonEB commonBike;

    /** Bicicleta Urban utilizada para comprobar la selección por coste. */
    private UrbanEB urbanBike;

    /**
     * Prepara la compañía, la estación y las bicicletas antes de cada prueba.
     */
    @Before
    public void setUp()
    {
        // Se reutiliza el singleton y se limpia para aislar las pruebas.
        company = EBCompany.getInstance("EBBike Cáceres");
        company.reset();
        station = new BikeStation("CC01", new Location(10, 10));
        company.addBikeStation(station);

        // Las bicicletas comparten la misma estación y destino.
        commonBike = new CommonEB(company, new Location(10, 10),
            new Location(15, 15), "EBCC0", 40);
        urbanBike = new UrbanEB(company, new Location(10, 10),
            new Location(15, 15), "EBCC1", 40);
    }

    /**
     * Comprueba que se pueden añadir docks y recuperarlos por identificador.
     */
    @Test
    public void testAddDock()
    {
        Dock firstDock = new StandardDock("CC01_001", 40, 0.4f, company);
        Dock secondDock = new StandardDock("CC01_002", 60, 0.6f, company);

        // Se añaden los docks y se comprueba su registro.
        station.anadirDock(firstDock);
        station.anadirDock(secondDock);

        assertEquals(2, station.getDocks().size());
        assertSame(firstDock, station.getDock("CC01_001"));
        assertSame(secondDock, station.getDock("CC01_002"));
        assertEquals(0, station.getNumberEVRecharged());
    }

    /**
     * Comprueba que una estación rechaza la incorporación de un dock null.
     */
    @Test(expected = NullPointerException.class)
    public void testAddNullDock()
    {
        // La estación debe rechazar una referencia inexistente.
        station.anadirDock(null);
    }

    /**
     * Comprueba que se obtiene el primer dock compatible y libre.
     */
    @Test
    public void testGetFirstCompatibleDock()
    {
        Dock slower = new StandardDock("CC01_001", 20, 0.2f, company);
        Dock faster = new StandardDock("CC01_002", 80, 0.4f, company);
        Dock priority = new PriorityDock("CC01_003", 100, 0.5f, company);

        // El dock prioritario no admite una bicicleta Common.
        station.anadirDock(slower);
        station.anadirDock(faster);
        station.anadirDock(priority);

        assertSame(faster, station.getFirstCompatibleDock(commonBike));
    }

    /**
     * Comprueba que se elige el dock compatible de menor coste efectivo.
     */
    @Test
    public void testGetCheapestCompatibleDock()
    {
        Dock standard = new StandardDock("CC01_001", 20, 0.2f, company);
        Dock solar = new SolarDock("CC01_002", 80, 0.1f, company);
        station.anadirDock(standard);
        station.anadirDock(solar);

        // El descuento solar hace que 0.1 euros por Wh sea más barato.
        assertSame(solar, station.getCheapestCompatibleDock(urbanBike));
    }

    /**
     * Comprueba que se elige el dock compatible de mayor velocidad.
     */
    @Test
    public void testGetFastestCompatibleDock()
    {
        Dock slower = new StandardDock("CC01_001", 20, 0.2f, company);
        Dock faster = new SolarDock("CC01_002", 80, 0.4f, company);
        Dock priority = new PriorityDock("CC01_003", 120, 0.1f, company);
        station.anadirDock(slower);
        station.anadirDock(faster);
        station.anadirDock(priority);

        // El dock prioritario no admite una bicicleta Urban.
        assertSame(faster, station.getFastestCompatibleDock(urbanBike));
    }

    /**
     * Comprueba que los métodos de selección rechazan bicicletas null.
     */
    @Test(expected = NullPointerException.class)
    public void testCompatibleDockRejectsNullBike()
    {
        // La búsqueda necesita una bicicleta para evaluar compatibilidad.
        station.getFirstCompatibleDock(null);
    }
    /**
     * Comprueba que la colección de docks no puede modificarse desde fuera.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testDocksAreUnmodifiable()
    {
        // La vista pública protege el conjunto interno de la estación.
        station.getDocks().clear();
    }

}
