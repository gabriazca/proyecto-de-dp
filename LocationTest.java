import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Pruebas de la clase Location.
 *
 * @author DP Classes
 * @version 2026
 */
public class LocationTest
{
    // Fixtures: ubicaciones que utilizaremos en las pruebas.
    /** Primera ubicación utilizada en las pruebas. */
    private Location location1;

    /** Segunda ubicación utilizada en las pruebas. */
    private Location location2;

    /**
     * Prepara las ubicaciones necesarias antes de cada prueba.
     */
    @Before
    public void setUp()
    {
        // Se preparan dos posiciones para reutilizarlas en las pruebas.
        location1 = new Location(2, 3);
        location2 = new Location(7, 5);
    }

    /**
     * Comprueba que se calcula correctamente la distancia
     * entre dos ubicaciones utilizando la distancia de Chebyshev.
     */
    @Test
    public void testDistance()
    {
        // La diferencia en X es 5 y en Y es 2.
        assertEquals(5, location1.distancia(location2));

        // Comprobamos también la distancia en sentido contrario.
        assertEquals(5, location2.distancia(location1));

        // La distancia de una ubicación a sí misma es cero.
        assertEquals(0, location1.distancia(location1));
    }

    /**
     * Comprueba que se obtiene correctamente la siguiente ubicación
     * al avanzar hacia un destino.
     */
    @Test
    public void testAdjacentLocations()
    {
        // Desde (2,3), el siguiente paso hacia (7,5) es (3,4).
        Location siguiente = location1.siguienteUbicacion(location2);

        assertEquals(new Location(3, 4), siguiente);

        // Comprobamos que la nueva ubicación está a un paso del origen.
        assertEquals(1, location1.distancia(siguiente));

        // Si solo cambia X, Y permanece igual.
        Location siguienteHorizontal =
            new Location(2, 3).siguienteUbicacion(new Location(5, 3));

        assertEquals(new Location(3, 3), siguienteHorizontal);

        // Si solo cambia Y, X permanece igual.
        Location siguienteVertical =
            new Location(2, 3).siguienteUbicacion(new Location(2, 6));

        assertEquals(new Location(2, 4), siguienteVertical);
    }

    /**
     * Comprueba también los nombres de método especificados en inglés.
     */
    @Test
    public void testEnglishMethodNames()
    {
        assertEquals(5, location1.distance(location2));
        assertEquals(new Location(3, 4), location1.nextLocation(location2));
    }

}
