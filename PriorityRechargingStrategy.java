
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Estrategia de recarga para bicicletas Priority.
 * Selecciona el PriorityDock alcanzable cuya estación queda más cerca
 * del destino final.
 */
public class PriorityRechargingStrategy implements RechargingStrategy {

    // Constructor de la estrategia Priority.
    public PriorityRechargingStrategy() { }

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

            // Filtramos los PriorityDock.
            List<Dock> available = new ArrayList<>();

            for (Dock dock : reachable) {
                if (dock instanceof PriorityDock) {
                    available.add(dock);
                }
            }

            // Ordenamos según la distancia al destino.
            Collections.sort(available,
                    new PriorityDockComparator(
                            eb.getTargetLocation()));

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