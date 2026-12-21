
import java.util.Comparator;

/**
 * Compara dos docks según su velocidad de carga,
 * en orden descendente.
 *
 * En caso de empate, utiliza la posición de las estaciones
 * y la posición de los docks dentro de ellas.
 *
 * @author DP Clasess
 * @version 2026.12.13
 */
public class PremiumDockComparator implements Comparator<Dock>
{

    /**
     * Compara dos docks según su velocidad de carga
     * y sus posiciones dentro de la empresa.
     *
     * @param dock1 primer dock que se va a comparar
     * @param dock2 segundo dock que se va a comparar
     * @return resultado de la comparación
     */
    @Override
    public int compare(Dock dock1, Dock dock2)
    {
        // Se comparan las velocidades en orden descendente.
        int resultado = Integer.compare(
                dock2.getChargingSpeed(),
                dock1.getChargingSpeed());

        // Si las velocidades coinciden, se comparan las estaciones.
        if (resultado == 0) {
            EBCompany company = dock1.getCompany();

            // Se localiza la estación de cada dock.
            BikeStation estacion1 =
                    buscarEstacion(company, dock1);
            BikeStation estacion2 =
                    buscarEstacion(company, dock2);

            // Se compara la posición de las estaciones.
            resultado = Integer.compare(
                    company.getStationPosition(estacion1),
                    company.getStationPosition(estacion2));

            // Si están en la misma posición, se comparan
            // las posiciones de los docks dentro de sus estaciones.
            if (resultado == 0) {
                resultado = Integer.compare(
                        estacion1.getDockPosition(dock1),
                        estacion2.getDockPosition(dock2));
            }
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

        // Se recorren las estaciones hasta encontrar el dock.
        for (BikeStation station : company.getStations()) {
            if (station.getDocks().contains(dock)) {
                resultado = station;
                break;
            }
        }

        return resultado;
    }
}
