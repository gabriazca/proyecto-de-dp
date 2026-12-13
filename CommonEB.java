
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
<<<<<<< HEAD
     * Calcula la posición de recarga más conveniente.
     * Selecciona un StandardDock al que pueda llegar.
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

        // Se busca un StandardDock libre en la estación.
        Dock dockLibre = null;

        if (station != null) {
            for (Dock dock : station.getDocks()) {
                if (dock.isFree() && dock instanceof StandardDock) {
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
     * Realiza la recarga y notifica a la empresa.
     */
    @Override
    public void recharge()
    {
        // Aquí implementaremos la recarga y la notificación.
>>>>>>> 993b18e944c81260089cf6fcb9011bee1d24cfe0
    }
}
