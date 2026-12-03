import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Pruebas unitarias de la clase BikeStation.
 *
 * @author DP Classes
 * @version 2026
 */
public class BikeStationTest
{
    // Fixtures: objetos necesarios para realizar las pruebas.
    private BikeStation station;
    private Dock dock1;
    private Dock dock2;

    /**
     * Prepara la estación y los docks antes de cada prueba.
     */
    @Before
    public void setUp()
    {
        station = new BikeStation("CC01", new Location(10, 11));
        dock1 = new Dock("CC01_001", 40, 0.4f);
        dock2 = new Dock("CC01_002", 60, 0.6f);
    }

    /**
     * Comprueba que se pueden añadir docks correctamente
     * y que quedan almacenados en la estación.
     */
    @Test
    public void testAddDock()
    {
        // Añadimos los dos docks a la estación.
        station.anadirDock(dock1);
        station.anadirDock(dock2);

        // Comprobamos que se han añadido los dos docks.
        assertEquals(2, station.getDocks().size());

        // Comprobamos que podemos recuperar los docks añadidos.
        assertNotNull(station.getDock("CC01_001"));
        assertNotNull(station.getDock("CC01_002"));

        // Comprobamos que el número de bicicletas recargadas inicialmente es cero.
        assertEquals(0, station.getNumberEVRecharged());
    }

    /**
     * Comprueba que no se puede añadir un dock nulo.
     */
    @Test(expected = NullPointerException.class)
    public void testAddNullDock()
    {
        station.anadirDock(null);
    }
}
