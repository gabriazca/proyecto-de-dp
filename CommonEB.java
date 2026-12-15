
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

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
     * Calcula la posición de recarga más conveniente.
     * Selecciona un StandardDock libre al que pueda llegar.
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
                        // y que sea de tipo StandardDock.
                        if (dock.isFree() &&
                            dock instanceof StandardDock) {

                            // Si cumple las condiciones, se añade
                            // a la lista de docks disponibles.
                            docksDisponibles.add(dock);
                        }
                    }
                }
            }

            // Se comprueba que exista algún dock disponible.
            if (!docksDisponibles.isEmpty()) {

                // Se selecciona el primer dock disponible,
                // respetando el orden de las estaciones y los docks.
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
