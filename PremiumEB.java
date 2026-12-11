/**
 * Representa una bicicleta eléctrica de tipo Premium.
 * Solo puede recargar en docks UltraFastDock.
 */
public class PremiumEB extends ElectricBike
{
    /**
     * Constructor de PremiumEB.
     *
     * @param company empresa a la que pertenece la bicicleta
     * @param location localización inicial
     * @param targetLocation localización de destino
     * @param id identificador de la bicicleta
     * @param batteryCapacity capacidad de la batería
     */
    public PremiumEB(EBCompany company, Location location,
                     Location targetLocation, String id,
                     int batteryCapacity)
    {
        super(company, location, targetLocation, id, batteryCapacity);
    }
     /**
     * Selecciona el UltraFastDock más rápido al que puede llegar.
     */
    @Override
    public void calculateRechargingPosition()
    {
        // Aquí implementaremos la selección del dock.
    }

    /**
     * Realiza la recarga y notifica a la empresa.
     */
    @Override
    public void recharge()
    {
        // Aquí implementaremos la recarga y la notificación.
    }
}