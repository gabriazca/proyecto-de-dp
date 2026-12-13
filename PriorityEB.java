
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
<<<<<<< HEAD
     * Realiza la recarga utilizando únicamente PriorityDock.
     * No notifica a la empresa.
     */
    @Override
    public void recharge()
    {
        BikeStation station = company.getBikeStation(rechargingLocation);

        // Se busca un PriorityDock libre en la estación.
        Dock dockLibre = null;

        if (station != null) {
            for (Dock dock : station.getDocks()) {
                if (dock.isFree() && dock instanceof PriorityDock) {
                    dockLibre = dock;
                    break;
                }
            }
        }

        // Si se encuentra un dock libre, se realiza la recarga.
        if (dockLibre != null) {
            int whCargados = batteryCapacity - batteryLevel;

            // Se actualizan los datos de la bicicleta.
            docks.add(dockLibre);
            wsCharged = wsCharged + whCargados;
            incrementCharges();

            // Se realiza la recarga desde el propio dock.
            float coste = dockLibre.recharge(this, whCargados);

            // Se actualiza el coste de la bicicleta.
            chargestCost = chargestCost + coste;

            // Se completa la batería.
            batteryLevel = batteryCapacity;

            // Se libera el dock al terminar la recarga.
            dockLibre.release();

            // Se calcula de nuevo la ruta con la batería completa.
            calculateRoute();
        }
    }

    /**
     * Gestiona el desplazamiento de hasta dos localizaciones
     * por turno.
     *
     * @param step turno actual de la simulación
     */
    @Override
    public void act(int step)
    {
        // Aquí implementaremos el movimiento de PriorityEB.
    }

    /**
     * Reduce el nivel de batería según los saltos realizados.
     */
    @Override
    public void reduceBatteryLevel()
    {
        // Aquí implementaremos el consumo especial de batería.
=======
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
>>>>>>> 993b18e944c81260089cf6fcb9011bee1d24cfe0
    }
}
