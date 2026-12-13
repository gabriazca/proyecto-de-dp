
/**
 * Representa una bicicleta eléctrica de tipo Urban.
 * Puede recargar en docks StandardDock y SolarDock.
<<<<<<< HEAD
 *
 * @author
 * @version
 */
public class UrbanEB extends ElectricBike
{
    /**
     * Constructor de UrbanEB.
     *
     * @param company Compañía a la que pertenece la bicicleta.
     * @param location Ubicación inicial de la bicicleta.
     * @param targetLocation Destino de la bicicleta.
     * @param id Identificador de la bicicleta.
     * @param batteryCapacity Capacidad máxima de la batería.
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
        BikeStation station = company.getBikeStation(rechargingLocation);

        // Se busca un dock StandardDock o SolarDock libre.
        Dock dockLibre = null;

        if (station != null) {
            for (Dock dock : station.getDocks()) {
                if (dock.isFree() &&
                    (dock instanceof StandardDock ||
                     dock instanceof SolarDock)) {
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

            // Se notifica a la empresa de la recarga.
            company.notifyRecharge(dockLibre);
        }
=======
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
>>>>>>> 993b18e944c81260089cf6fcb9011bee1d24cfe0
    }
}
