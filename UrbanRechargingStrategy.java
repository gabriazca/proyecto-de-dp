
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Estrategia de recarga para bicicletas Urban.
 * Selecciona el StandardDock o SolarDock libre más barato y alcanzable.
 */
public class UrbanRechargingStrategy implements RechargingStrategy {

    // Constructor de la estrategia Urban.
    public UrbanRechargingStrategy() { }

    // Calcula y asigna la estación de recarga.
    @Override
    public void calculateRechargingPosition(ElectricBike eb) {

        // Limpiamos la ubicación de recarga anterior.
        eb.clearRechargingLocation();

        if (!eb.enoughBattery()) {

            // Buscamos la estación actual.
            Location currentStation =
                    RechargingSupport.findCurrentStation(eb);

            // Obtenemos los docks alcanzables.
            List<Dock> reachable =
                    RechargingSupport.findReachableDocks(eb);

            // Filtramos los StandardDock y SolarDock.
            List<Dock> available = new ArrayList<>();

            for (Dock dock : reachable) {
                if (dock instanceof StandardDock
                        || dock instanceof SolarDock) {
                    available.add(dock);
                }
            }

            // Ordenamos según el coste de recarga.
            Collections.sort(available, new UrbanDockComparator());

            // Asignamos la estación seleccionada.
            if (!available.isEmpty()) {
                Location selectedStation =
                        RechargingSupport.findStationLocation(
                                eb, available.get(0));

                eb.setRechargingLocation(selectedStation);
            }

            // Si no hay docks disponibles, mantenemos la estación actual.
            if (eb.getRechargingLocation() == null
                    && currentStation != null) {
                eb.setRechargingLocation(currentStation);
            }
        }
    }
}