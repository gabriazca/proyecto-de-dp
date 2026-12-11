
/**
 * Representa una bicicleta eléctrica de tipo Urban.
 * Puede recargar en docks StandardDock y SolarDock.
 */
public class UrbanEB extends ElectricBike
{
    /**
     * Constructor de UrbanEB.
     *
     * @param company empresa a la que pertenece la bicicleta
     * @param location localización inicial
     * @param targetLocation localización de destino
     * @param id identificador de la bicicleta
     * @param batteryCapacity capacidad de la batería
     */
    public UrbanEB(EBCompany company, Location location,
                   Location targetLocation, String id,
                   int batteryCapacity)
    {
        super(company, location, targetLocation, id, batteryCapacity);
    }

    /**
     * Selecciona el dock StandardDock o SolarDock más barato
     * al que puede llegar.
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
