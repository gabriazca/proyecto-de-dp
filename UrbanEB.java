
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Representa una bicicleta eléctrica de tipo Urban.
 * Puede recargar en docks StandardDock y SolarDock.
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
                        // y que sea de tipo StandardDock o SolarDock.
                        if (dock.isFree() &&
                            (dock instanceof StandardDock ||
                             dock instanceof SolarDock)) {

                            // Si cumple las condiciones, se añade
                            // a la lista de docks disponibles.
                            docksDisponibles.add(dock);
                        }
                    }
                }
            }

            // Se ordenan los docks disponibles utilizando
            // el comparador de UrbanDockComparator.
            Collections.sort(docksDisponibles,
                             new UrbanDockComparator());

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

                        // Ya se ha encontrado la estación,
                        // por lo que se termina el recorrido.
                        break;
                    }
                }
            }

            // Si no se ha encontrado ningún dock compatible
            // en otra estación alcanzable, la bicicleta permanece
            // en la estación en la que se encuentra actualmente.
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

            // Se notifica a la empresa indicando el dock y la bicicleta.
            company.notifyRecharge(dockLibre, this);
        }
    }
}
