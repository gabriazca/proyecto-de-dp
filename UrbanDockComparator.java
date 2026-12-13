import java.util.Comparator;

/**
 * Compara los docks para seleccionar el más barato.
 * En caso de empate, tiene en cuenta el orden de las
 * estaciones en la compañía y el orden de los docks
 * dentro de cada estación.
 *
 * @author
 * @version
 */
public class UrbanDockComparator implements Comparator<Dock>
{
    private EBCompany company;

    /**
     * Constructor de UrbanDockComparator.
     *
     * @param company Compañía a la que pertenecen las estaciones.
     */
    public UrbanDockComparator(EBCompany company)
    {
        this.company = company;
    }

    /**
     * Compara dos docks según su coste y su orden.
     *
     * @param dock1 Primer dock.
     * @param dock2 Segundo dock.
     * @return Resultado de la comparación.
     */
    @Override
    public int compare(Dock dock1, Dock dock2)
    {
        int resultado;

        // Primero, menor coste de carga.
        resultado = Float.compare(dock1.getChargingFee(),
                                  dock2.getChargingFee());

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