import java.util.*;

/**
 * Compara dos docks según la distancia de sus estaciones
 * al destino final, en orden ascendente.
 * En caso de empate, utiliza el orden de las estaciones
 * y de los docks.
 * @author DP Clasess
 * @version 2026.12.13
 */
public class PriorityDockComparator implements Comparator<Dock>
{
    /** Destino final utilizado para comparar las estaciones. */
    private Location targetLocation;

    /**
     * Constructor de PriorityDockComparator.
     * @param targetLocation destino final de la bicicleta.
     */
    public PriorityDockComparator(Location targetLocation)
    {
        this.targetLocation = targetLocation;
    }

    /**
     * Compara dos docks según la distancia de sus estaciones
     * al destino final.
     * @param dock1 El primer dock.
     * @param dock2 El segundo dock.
     * @return El resultado de la comparación.
     */
    @Override
    public int compare(Dock dock1, Dock dock2)
    {
        int resultado;

        // Se obtiene la empresa a la que pertenecen los docks.
        EBCompany company = dock1.getCompany();

        BikeStation bs1 = null;
        BikeStation bs2 = null;

        // Se buscan las estaciones a las que pertenece cada dock.
        for (BikeStation station : company.getStations()) {
            if (station.getDocks().contains(dock1)) {
                bs1 = station;
            }
            if (station.getDocks().contains(dock2)) {
                bs2 = station;
            }
        }

        // Se calcula la distancia de cada estación al destino final.
        int distancia1 = bs1.getLocation().distancia(targetLocation);
        int distancia2 = bs2.getLocation().distancia(targetLocation);

        // Se compara la distancia, de menor a mayor.
        resultado = Integer.compare(distancia1, distancia2);

        // Si hay empate, se compara el orden de las estaciones.
        if (resultado == 0) {
            resultado = Integer.compare(
                company.getStationPosition(bs1),
                company.getStationPosition(bs2));
        }

        // Si sigue habiendo empate, se compara el orden de los docks.
        if (resultado == 0) {
            resultado = Integer.compare(
                bs1.getDockPosition(dock1),
                bs2.getDockPosition(dock2));
        }

        return resultado;
    }
}