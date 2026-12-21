import java.util.ArrayList;
import java.util.List;

// Clase auxiliar que contiene operaciones comunes de las estrategias de recarga.
final class RechargingSupport {

    // Constructor privado para evitar crear objetos de esta clase.
    private RechargingSupport() {
    }

    // Busca la estación en la que se encuentra actualmente la bicicleta.
    static Location findCurrentStation(ElectricBike bike) {

        // Variable donde guardaremos la ubicación de la estación.
        Location currentStation = null;

        // Recorremos todas las estaciones de la compañía.
        for (BikeStation station : bike.getCompany().getStations()) {

            // Comprobamos si la ubicación de la bicicleta coincide con la estación.
            if (bike.getLocation().equals(station.getLocation())) {

                // Guardamos la ubicación de la estación encontrada.
                currentStation = station.getLocation();

                // Salimos del bucle porque ya hemos encontrado la estación.
                break;
            }
        }

        // Devolvemos la ubicación encontrada o null si no existe.
        return currentStation;
    }

    // Busca los docks libres de las estaciones que la bicicleta puede alcanzar.
    static List<Dock> findReachableDocks(ElectricBike bike) {

        // Creamos una lista para guardar los docks disponibles.
        List<Dock> result = new ArrayList<>();

        // Recorremos todas las estaciones de la compañía.
        for (BikeStation station : bike.getCompany().getStations()) {

            // Calculamos la distancia entre la bicicleta y la estación.
            int distance =
                    bike.getLocation().distancia(station.getLocation());

            // Calculamos la batería necesaria para llegar a la estación.
            int requiredEnergy =
                    distance * ElectricBike.MOVING_COST;

            // Comprobamos que la estación no sea la ubicación actual.
            boolean notCurrentStation =
                    !bike.getLocation().equals(station.getLocation());

            // Comprobamos si la bicicleta tiene batería suficiente.
            boolean enoughBattery =
                    bike.getBatteryLevel() >= requiredEnergy;

            // Comprobamos que la estación sea diferente y alcanzable.
            if (notCurrentStation && enoughBattery) {

                // Recorremos los docks de la estación.
                for (Dock dock : station.getDocks()) {

                    // Comprobamos si el dock está libre.
                    if (dock.isFree()) {

                        // Añadimos el dock libre a la lista de resultados.
                        result.add(dock);
                    }
                }
            }
        }

        // Devolvemos la lista de docks encontrados.
        return result;
    }

    // Busca la estación a la que pertenece un dock determinado.
    static Location findStationLocation(ElectricBike bike, Dock dock) {

        // Variable donde guardaremos la ubicación de la estación.
        Location stationLocation = null;

        // Recorremos todas las estaciones de la compañía.
        for (BikeStation station : bike.getCompany().getStations()) {

            // Comprobamos si el dock pertenece a esta estación.
            if (station.getDocks().contains(dock)) {

                // Guardamos la ubicación de la estación.
                stationLocation = station.getLocation();

                // Salimos del bucle porque ya hemos encontrado la estación.
                break;
            }
        }

        // Devolvemos la ubicación encontrada o null si no existe.
        return stationLocation;
    }
}