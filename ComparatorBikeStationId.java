import java.util.Comparator;

/**
 * Compara dos estaciones de bicicletas según su identificador,
 * en orden ascendente.
 * @author DP Clasess
 * @version 2026.10.13
 */
public class ComparatorBikeStationId implements Comparator<BikeStation>
{
    /**
     * Compara dos estaciones según sus identificadores.
     * @param bs1 La primera estación que se va a comparar.
     * @param bs2 La segunda estación que se va a comparar.
     * @return Un número negativo, cero o positivo según el orden
     * de sus identificadores.
     */
    @Override
    public int compare(BikeStation bs1, BikeStation bs2) {
        // El identificador define el orden ascendente de las estaciones.
        int resultado = bs1.getIdentificador().compareTo(bs2.getIdentificador());
        return resultado;
    }
}