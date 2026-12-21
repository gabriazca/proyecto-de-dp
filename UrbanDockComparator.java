
import java.util.Comparator;

/**
 * Compara dos docks según su coste de carga,
 * en orden ascendente.
 *
 * En caso de empate, utiliza el orden de las estaciones
 * y de los docks.
 *
 * @author DP Clasess
 * @version 2026.12.13
 */
public class UrbanDockComparator implements Comparator<Dock>
{
    /**
     * Compara dos docks según su coste efectivo de carga.
     *
     * @param dock1 primer dock que se va a comparar
     * @param dock2 segundo dock que se va a comparar
     * @return resultado de la comparación según los criterios establecidos
     */
    @Override
    public int compare(Dock dock1, Dock dock2)
    {
        // Se calcula el coste efectivo de cada dock.
        float coste1 = calcularCosteEfectivo(dock1);
        float coste2 = calcularCosteEfectivo(dock2);

        // Se comparan los costes de menor a mayor.
        int resultado = Float.compare(coste1, coste2);

        // Si hay empate, se comparan las posiciones de las estaciones.
        if (resultado == 0) {
            EBCompany company = dock1.getCompany();

            // Se localiza la estación a la que pertenece cada dock.
            BikeStation estacion1 = buscarEstacion(company, dock1);
            BikeStation estacion2 = buscarEstacion(company, dock2);

            // Se compara la posición de las estaciones.
            resultado = Integer.compare(
                    company.getStationPosition(estacion1),
                    company.getStationPosition(estacion2));

            // Si continúa el empate, se comparan las posiciones de los docks.
            if (resultado == 0) {
                resultado = Integer.compare(
                        estacion1.getDockPosition(dock1),
                        estacion2.getDockPosition(dock2));
            }
        }

        return resultado;
    }

    /**
     * Calcula el coste efectivo de carga de un dock.
     *
     * Los SolarDock tienen una reducción del diez por ciento.
     *
     * @param dock dock cuyo coste se quiere calcular
     * @return coste efectivo de carga
     */
    private float calcularCosteEfectivo(Dock dock)
    {
        // Se obtiene la tarifa original del dock.
        float resultado = dock.getChargingFee();

        // Se aplica el descuento correspondiente a los SolarDock.
        if (dock instanceof SolarDock) {
            resultado = resultado * 0.90f;
        }

        return resultado;
    }

    /**
     * Busca la estación de una empresa que contiene un dock.
     *
     * @param company empresa cuyas estaciones se recorren
     * @param dock dock cuya estación se quiere localizar
     * @return estación que contiene el dock o null si no se encuentra
     */
    private BikeStation buscarEstacion(EBCompany company, Dock dock)
    {
        BikeStation resultado = null;

        // Se recorren las estaciones hasta localizar el dock.
        for (BikeStation station : company.getStations()) {
            if (station.getDocks().contains(dock)) {
                resultado = station;
                break;
            }
        }

        return resultado;
    }
}
