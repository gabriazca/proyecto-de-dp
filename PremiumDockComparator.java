
import java.util.*;

/**
 * Compara dos docks según su velocidad de carga,
 * en orden descendente.
 * En caso de empate, utiliza el orden de las estaciones
 * y de los docks.
 * @author DP Clasess
 * @version 2026.12.13
 */
public class PremiumDockComparator implements Comparator<Dock>
{
    /**
     * Compara dos docks según su velocidad de carga.
     * @param dock1 El primer dock.
     * @param dock2 El segundo dock.
     * @return El resultado de la comparación.
     */
    @Override
    public int compare(Dock dock1, Dock dock2)
    {
        int resultado;

        resultado = Integer.compare(dock2.getChargingSpeed(),
                                    dock1.getChargingSpeed());

        if (resultado == 0) {
            EBCompany company = dock1.getCompany();

            BikeStation bs1 = null;
            BikeStation bs2 = null;

            for (BikeStation station : company.getStations()) {
                if (station.getDocks().contains(dock1)) {
                    bs1 = station;
                }
                if (station.getDocks().contains(dock2)) {
                    bs2 = station;
                }
            }

            resultado = Integer.compare(
                company.getStationPosition(bs1),
                company.getStationPosition(bs2));

            if (resultado == 0) {
                resultado = Integer.compare(
                    bs1.getDockPosition(dock1),
                    bs2.getDockPosition(dock2));
            }
        }

        return resultado;
    }
}
