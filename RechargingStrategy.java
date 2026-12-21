
/**
 * Define el contrato que deben cumplir las estrategias
 * encargadas de seleccionar la ubicación de recarga
 * de una bicicleta eléctrica.
 *
 * Cada implementación establece sus propios criterios
 * para elegir una ubicación de recarga.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026
 */
public interface RechargingStrategy
{
    /**
     * Calcula y establece la ubicación donde debe recargar
     * la bicicleta eléctrica.
     *
     * @param eb bicicleta eléctrica cuya ubicación de recarga
     *           se quiere calcular
     */
    void calculateRechargingPosition(ElectricBike eb);
}
