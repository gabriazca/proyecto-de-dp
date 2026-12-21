
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Estrategia de recarga para bicicletas Common.
 * Selecciona la estación alcanzable que minimiza el recorrido total
 * hasta el destino y dispone de un StandardDock libre.
 */
public class CommonRechargingStrategy implements RechargingStrategy {

    // Constructor de la estrategia Common.
    public CommonRechargingStrategy() { }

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

            // Filtramos los StandardDock.
            List<Dock> available = new ArrayList<>();

            for (Dock dock : reachable) {
                if (dock instanceof StandardDock) {
                    available.add(dock);
                }
            }

            // Ordenamos según la distancia total del recorrido.
            Collections.sort(available,
                    new CommonDockComparator(
                            eb.getLocation(),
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
