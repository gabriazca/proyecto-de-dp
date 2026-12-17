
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
     * @param location localización inicial de la bicicleta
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
    // Si ya ha llegado a su destino final, permanece parada.
    if (location.equals(targetLocation)) {
        idleCount++;
    }
    // Si ya está en la estación de recarga asignada, espera allí.
    else if (rechargingLocation != null &&
             location.equals(rechargingLocation)) {
        idleCount++;
    }
    else {
        Location destino;

        // Se decide si debe dirigirse a la estación o al destino final.
        if (rechargingLocation != null) {
            destino = rechargingLocation;
        } else {
            destino = targetLocation;
        }

        // Se comprueba que tenga batería para realizar el primer salto.
        if (batteryLevel >= MOVING_COST) {

            // Se calcula la siguiente posición y se consume batería.
            Location siguiente = location.siguienteUbicacion(destino);
            reduceBatteryLevel();
            location = siguiente;

            // Si llega al destino final, se guarda el turno de llegada.
            if (location.equals(targetLocation)) {
                arrivingStep = step;
            }
            // Si llega a la estación, intenta recargar.
            else if (rechargingLocation != null &&
                     location.equals(rechargingLocation)) {
                recharge();
            }
            else {
                // Se comprueba que tenga batería para el segundo salto.
                if (batteryLevel >= MOVING_COST) {

                    // Se realiza el segundo salto.
                    siguiente = location.siguienteUbicacion(destino);
                    reduceBatteryLevel();
                    location = siguiente;

                    // Se comprueba si ha llegado al destino final.
                    if (location.equals(targetLocation)) {
                        arrivingStep = step;
                    }
                    // Se comprueba si ha llegado a la estación.
                    else if (rechargingLocation != null &&
                             location.equals(rechargingLocation)) {
                        recharge();
                    }
                }
            }
        }
    }
}

}
