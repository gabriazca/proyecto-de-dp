import java.util.*;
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
    // Se guarda la ubicación de la estación actual.
    Location estacionActual = null;

    // Lista donde se almacenan los docks compatibles y libres.
    List<Dock> docksDisponibles = new ArrayList<Dock>();

    // Solo se buscan estaciones si la bicicleta no tiene
    // batería suficiente para llegar directamente al destino.
    if (!enoughBattery()) {

        // Se obtiene un iterador para recorrer las estaciones
        // de la empresa.
        Iterator<BikeStation> it = company.getStations().iterator();

        while (it.hasNext()) {

            // Se obtiene la siguiente estación.
            BikeStation station = it.next();

            // Se calcula la distancia entre la bicicleta
            // y la estación.
            int distanciaActual =
                location.distancia(station.getLocation());

            // Se calcula la energía necesaria para llegar
            // hasta esa estación.
            int energiaNecesaria = distanciaActual * MOVING_COST;

            // Se guarda la estación en la que está la bicicleta.
            if (location.equals(station.getLocation())) {
                estacionActual = station.getLocation();
            }

            // No se elige la estación actual como primera parada.
            // Además, se comprueba que la bicicleta tenga
            // batería suficiente para llegar a la estación.
            if (!location.equals(station.getLocation()) &&
                batteryLevel >= energiaNecesaria) {

                // Se recorren todos los docks de la estación.
                for (Dock dock : station.getDocks()) {

                    // Se comprueba que el dock esté libre
                    // y que sea de tipo PriorityDock.
                    if (dock.isFree() &&
                        dock instanceof PriorityDock) {

                        // Si cumple las condiciones, se añade
                        // a la lista de docks disponibles.
                        docksDisponibles.add(dock);
                    }
                }
            }
        }

        // Se ordenan los docks disponibles utilizando
        // el comparador de PriorityDockComparator.
        // Primero se selecciona el dock cuya estación
        // esté más cerca del destino final.
        // En caso de empate, se respeta el orden
        // de las estaciones y de los docks.
        Collections.sort(docksDisponibles,
                         new PriorityDockComparator(targetLocation));

        // Se comprueba que exista algún dock disponible.
        if (!docksDisponibles.isEmpty()) {

            // Se selecciona el primer dock de la lista,
            // que es el mejor según el comparador.
            Dock mejorDock = docksDisponibles.get(0);

            // Se recorren de nuevo las estaciones para encontrar
            // aquella a la que pertenece el dock seleccionado.
            for (BikeStation station : company.getStations()) {

                // Se comprueba si la estación contiene
                // el dock que se ha seleccionado.
                if (station.getDocks().contains(mejorDock)) {

                    // Se guarda la ubicación de esa estación
                    // como próxima parada de recarga.
                    rechargingLocation = station.getLocation();

                    // Ya se ha encontrado la estación.
                    break;
                }
            }
        }

        // Si no se ha encontrado ningún dock compatible
        // en otra estación alcanzable, permanece en la actual.
        if (rechargingLocation == null && estacionActual != null) {
            rechargingLocation = estacionActual;
        }
    }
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
            // Si no ha llegado, realiza el segundo salto.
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
