import java.util.Comparator;

/**
 * Compara los docks para seleccionar el UltraFastDock
 * con mayor velocidad de carga.
 * En caso de empate, tiene en cuenta el orden de las
 * estaciones en la compañía y el orden de los docks
 * dentro de cada estación.
 *
 * @author
 * @version
 */
public class PremiumDockComparator implements Comparator<Dock>
{
    private EBCompany company;

    /**
     * Constructor de PremiumDockComparator.
     *
     * @param company Compañía a la que pertenecen las estaciones.
     */
    public PremiumDockComparator(EBCompany company)
    {
        this.company = company;
    }

    /**
     * Compara dos docks según su velocidad y su orden.
     *
     * @param dock1 Primer dock.
     * @param dock2 Segundo dock.
     * @return Resultado de la comparación.
     */
    @Override
    public int compare(Dock dock1, Dock dock2)
    {
        int resultado;

        // Primero, mayor velocidad de carga.
        resultado = Integer.compare(dock2.getChargingSpeed(),
                                    dock1.getChargingSpeed());

        BikeStation bs1 = null;
        BikeStation bs2 = null;

        // Buscamos las estaciones a las que pertenecen los docks.
        for (BikeStation station : company.getStations()) {
            if (station.getDocks().contains(dock1)) {
                bs1 = station;
            }
            if (station.getDocks().contains(dock2)) {
                bs2 = station;
            }
        }

        // Segundo, orden de las estaciones en la compañía.
        if (resultado == 0) {
            resultado = Integer.compare(
                company.getStationPosition(bs1),
                company.getStationPosition(bs2));
        }

        // Tercero, orden de los docks dentro de la estación.
        if (resultado == 0) {
            resultado = Integer.compare(
                bs1.getDockPosition(dock1),
                bs2.getDockPosition(dock2));
        }

        return resultado;
    }
}