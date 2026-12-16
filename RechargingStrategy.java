
/**
 * Define la estrategia para seleccionar
 * la ubicación de recarga de una bicicleta.
 *
 * @author
 * @version
 */
public interface RechargingStrategy
{
    /**
     * Calcula la ubicación de recarga más conveniente.
     *
     * @param eb bicicleta eléctrica que necesita recargar
     */
    public void calculateRechargingPosition(ElectricBike eb);
}
