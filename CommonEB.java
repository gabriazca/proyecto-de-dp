


/**
 * Representa una bicicleta eléctrica de tipo Common.
 * Solo puede recargar en docks StandardDock.
 *
 * @author
 * @version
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
        // Se obtiene la estación donde debe recargar la bicicleta.
        BikeStation station =
            company.getBikeStation(rechargingLocation);

        // Se guarda el dock libre donde se realizará la recarga.
        Dock dockLibre = null;

        if (station != null) {

            // Se recorren los docks de la estación.
            for (Dock dock : station.getDocks()) {

                // Se busca un StandardDock que esté libre.
                if (dock.isFree() && dock instanceof StandardDock) {
                    dockLibre = dock;
                    break;
                }
            }
        }

        // Si se encuentra un dock libre, se realiza la recarga.
        if (dockLibre != null) {

            // Se calcula la energía que necesita la bicicleta.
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

            // Se notifica a la empresa indicando el dock y la bicicleta.
            company.notifyRecharge(dockLibre, this);
        }
    }
}
