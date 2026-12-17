
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Estrategia de recarga para bicicletas Urban.
 * Selecciona el StandardDock o SolarDock más barato.
 *
 * @author
 * @version
 */
public class UrbanRechargingStrategy implements RechargingStrategy
{
    /**
     * Calcula la ubicación de recarga más conveniente
     * para una bicicleta Urban.
     *
     * @param eb bicicleta eléctrica que necesita recargar
     */
    @Override
    public void calculateRechargingPosition(ElectricBike eb)
    {
        // Se guarda la ubicación de la estación actual.
        Location estacionActual = null;

        // Lista donde se almacenan los docks compatibles y libres.
        List<Dock> docksDisponibles = new ArrayList<Dock>();

        // Se elimina cualquier ubicación de recarga anterior.
        eb.rechargingLocation = null;

        // Solo se buscan estaciones si la bicicleta no tiene
        // batería suficiente para llegar directamente al destino.
        if (!eb.enoughBattery()) {

            // Se recorren las estaciones de la empresa.
            Iterator<BikeStation> it =
                eb.company.getStations().iterator();

            while (it.hasNext()) {

                // Se obtiene la siguiente estación.
                BikeStation station = it.next();

                // Se calcula la distancia entre la bicicleta
                // y la estación.
                int distanciaActual =
                    eb.location.distancia(station.getLocation());

                // Se calcula la energía necesaria para llegar.
                int energiaNecesaria =
                    distanciaActual * ElectricBike.MOVING_COST;

                // Se guarda la estación actual.
                if (eb.location.equals(station.getLocation())) {
                    estacionActual = station.getLocation();
                }

                // No se elige la estación actual como primera parada.
                // Se comprueba que tenga batería suficiente.
                if (!eb.location.equals(station.getLocation()) &&
                    eb.batteryLevel >= energiaNecesaria) {

                    // Se recorren los docks de la estación.
                    for (Dock dock : station.getDocks()) {

                        // Solo se admiten StandardDock y SolarDock libres.
                        if (dock.isFree() &&
                            (dock instanceof StandardDock ||
                             dock instanceof SolarDock)) {

                            docksDisponibles.add(dock);
                        }
                    }
                }
            }

            // Se ordenan los docks según su coste
            // y los criterios de desempate del comparador.
            Collections.sort(docksDisponibles,
                             new UrbanDockComparator());

            // Se comprueba que exista algún dock disponible.
            if (!docksDisponibles.isEmpty()) {

                // Se selecciona el primer dock de la lista.
                Dock mejorDock = docksDisponibles.get(0);

                // Se busca la estación a la que pertenece.
                for (BikeStation station : eb.company.getStations()) {

                    if (station.getDocks().contains(mejorDock)) {

                        // Se establece la ubicación de recarga.
                        eb.rechargingLocation = station.getLocation();
                        break;
                    }
                }
            }

            // Si no encuentra otro dock compatible,
            // permanece en la estación actual.
            if (eb.rechargingLocation == null &&
                estacionActual != null) {

                eb.rechargingLocation = estacionActual;
            }
        }
    }
}
