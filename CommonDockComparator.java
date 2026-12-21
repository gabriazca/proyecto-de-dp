import java.util.Comparator;

/**
 * Compara docks compatibles con bicicletas Common.
 * Minimiza la suma de las distancias desde la bicicleta a la estación
 * y desde la estación al destino. En caso de empate, aplica velocidad
 * decreciente, tarifa creciente e identificador.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026
 */
public class CommonDockComparator implements Comparator<Dock>
{
    /** Ubicación actual desde la que parte la bicicleta. */
    private final Location currentLocation;

    /** Destino final utilizado para comparar las estaciones. */
    private final Location targetLocation;

    /**
     * Construye el comparador para un origen y destino determinados.
     *
     * @param currentLocation ubicación actual de la bicicleta
     * @param targetLocation destino final de la bicicleta
     * @throws NullPointerException si el destino es null
     */
    public CommonDockComparator(Location currentLocation,
                                Location targetLocation)
    {
        // Ambas ubicaciones son necesarias para calcular el recorrido total.
        if (currentLocation == null || targetLocation == null) {
            throw new NullPointerException(
                "El origen y el destino no pueden ser null");
        }
        this.currentLocation = currentLocation;
        this.targetLocation = targetLocation;
    }

    /**
     * Compara dos docks según la distancia total pasando por sus estaciones.
     *
     * @param first primer dock
     * @param second segundo dock
     * @return resultado de la comparación
     */
    @Override
    public int compare(Dock first, Dock second)
    {
        BikeStation firstStation = buscarEstacion(first);
        BikeStation secondStation = buscarEstacion(second);

        // Se prioriza la estación que deja menos distancia hasta el destino.
        int firstDistance = currentLocation.distancia(firstStation.getLocation())
                + firstStation.getLocation().distancia(targetLocation);
        int secondDistance = currentLocation.distancia(secondStation.getLocation())
                + secondStation.getLocation().distancia(targetLocation);
        int resultado = Integer.compare(firstDistance, secondDistance);

        // Si ambas estaciones están igual de cerca, se aplican los criterios
        // generales de ordenación de docks.
        if (resultado == 0) {
            resultado = new ComparatorDocks().compare(first, second);
        }

        return resultado;
    }

    /**
     * Busca la estación que contiene el dock recibido.
     *
     * @param dock dock cuya estación se busca
     * @return estación correspondiente
     * @throws IllegalArgumentException si el dock no pertenece a la empresa
     */
    private BikeStation buscarEstacion(Dock dock)
    {
        BikeStation resultado = null;
        EBCompany company = dock.getCompany();

        // Se localiza la estación que contiene el dock.
        for (BikeStation station : company.getStations()) {
            if (station.getDocks().contains(dock)) {
                resultado = station;
                break;
            }
        }

        if (resultado == null) {
            throw new IllegalArgumentException(
                "El dock no pertenece a ninguna estación de su compañía");
        }

        return resultado;
    }
}
