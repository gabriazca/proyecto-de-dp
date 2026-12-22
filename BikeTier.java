/**
 * Identifica las categorías de bicicletas eléctricas utilizadas
 * para seleccionar el subtipo concreto que se crea en la demostración.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026
 */
public enum BikeTier
{
    /** Bicicleta con prioridad de recarga. */
    PRIORITY,

    /** Bicicleta de uso común. */
    COMMON,

    /** Bicicleta urbana. */
    URBAN,

    /** Bicicleta de gama premium. */
    PREMIUM;

    /**
     * Obtiene el número de categorías de bicicleta disponibles.
     *
     * @return número de valores del enumerado
     */
    public static int numTiers()
    {
        // El número de categorías se obtiene directamente del enumerado.
        int resultado = BikeTier.values().length;
        return resultado;
    }
}
