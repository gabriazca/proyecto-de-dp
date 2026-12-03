import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Pruebas unitarias de la clase Dock.
 *
 * @author DP Classes
 * @version 2026
 */
public class DockTest
{
    // Fixtures: objetos necesarios para realizar las pruebas.
    private EBCompany company;
    private ElectricBike bike;
    private Dock dock;

    /**
     * Prepara la empresa, la bicicleta y el dock
     * antes de ejecutar cada prueba.
     */
    @Before
    public void setUp()
    {
        company = new EBCompany("EBBike Cáceres");

        bike = new ElectricBike(
            company,
            new Location(10, 10),
            new Location(15, 15),
            "EBCC0",
            15
        );

        dock = new Dock("CC01_001", 40, 0.4f);
    }

    /**
     * Comprueba que una recarga actualiza correctamente
     * el coste, registra la bicicleta y ocupa el dock.
     */
    @Test
    public void testRecharge()
    {
        // Comprobamos que inicialmente el dock está libre.
        assertTrue(dock.isFree());

        // La bicicleta recarga 10 Wh.
        float coste = dock.recharge(bike, 10);

        // Comprobamos que el coste es de 4 euros.
        assertEquals(4.0f, coste, 0.001f);

        // Comprobamos que la bicicleta queda registrada.
        assertTrue(dock.getBikesRecharged().contains(bike));

        // Comprobamos que hay una bicicleta registrada.
        assertEquals(1, dock.getNumerEVRecharged());

        // Comprobamos que el dock queda ocupado.
        assertFalse(dock.isFree());

        // Comprobamos la recaudación mediante su representación textual.
        assertTrue(dock.toString().contains("4.0€"));
    }
}