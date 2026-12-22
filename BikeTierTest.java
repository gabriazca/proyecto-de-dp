import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Pruebas unitarias del enumerado BikeTier.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026
 */
public class BikeTierTest
{
    /**
     * Comprueba que se definen las cuatro categorías de bicicleta.
     */
    @Test
    public void testNumberOfTiers()
    {
        // El enumerado contiene exactamente cuatro categorías.
        assertEquals(4, BikeTier.numTiers());
        assertEquals(4, BikeTier.values().length);
    }

    /**
     * Comprueba el orden de categorías utilizado por EBikeDemo.
     */
    @Test
    public void testTierOrder()
    {
        // Se comprueba el orden cíclico utilizado al crear la flota.
        assertEquals(BikeTier.PRIORITY, BikeTier.values()[0]);
        assertEquals(BikeTier.COMMON, BikeTier.values()[1]);
        assertEquals(BikeTier.URBAN, BikeTier.values()[2]);
        assertEquals(BikeTier.PREMIUM, BikeTier.values()[3]);
    }
}