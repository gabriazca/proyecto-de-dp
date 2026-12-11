
/**
 * Representa una bicicleta eléctrica de tipo Priority.
 * Puede desplazarse hasta dos localizaciones por turno
 * y solo puede recargar en docks PriorityDock.
 */
public class PriorityEB extends ElectricBike
{
    /**
     * Constructor de PriorityEB.
     *
     * @param company empresa a la que pertenece la bicicleta
     * @param location localización inicial
     * @param targetLocation localización de destino
     * @param id identificador de la bicicleta
     * @param batteryCapacity capacidad de la batería
     */
    public PriorityEB(EBCompany company, Location location,
                      Location targetLocation, String id,
                      int batteryCapacity)
    {
        super(company, location, targetLocation, id, batteryCapacity);
    }

    /**
     * Selecciona el PriorityDock más cercano al destino final
     * al que puede llegar.
     */
    @Override
    public void calculateRechargingPosition()
    {
        // Aquí implementaremos la selección del dock.
    }

    /**
     * Gestiona el desplazamiento de hasta dos localizaciones
     * por turno.
     */
    @Override
    public void act(int step)
    {
        // Aquí implementaremos el desplazamiento especial.
    }

    /**
     * Reduce el nivel de batería según los saltos realizados.
     */
    @Override
    public void reduceBatteryLevel()
    {
        // Aquí implementaremos el consumo especial de batería.
    }

    /**
     * Realiza la recarga utilizando únicamente PriorityDock.
     * No notifica a la empresa.
     */
    @Override
    public void recharge()
    {
        // Aquí implementaremos la recarga.
    }
}
