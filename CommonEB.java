
/**
 * Representa una bicicleta eléctrica de tipo Common.
 * Solo puede recargar en docks StandardDock.
 */
public class CommonEB extends ElectricBike
{
    /**
     * Constructor de CommonEB.
     *
     * @param company empresa a la que pertenece la bicicleta
     * @param location localización inicial
     * @param targetLocation localización de destino
     * @param id identificador de la bicicleta
     * @param batteryCapacity capacidad de la batería
     */
    public CommonEB(EBCompany company, Location location,
                    Location targetLocation, String id,
                    int batteryCapacity)
    {
        super(company, location, targetLocation, id, batteryCapacity);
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
