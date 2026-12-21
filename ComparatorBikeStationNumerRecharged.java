import java.util.Comparator;

/**
 * Compara dos estaciones de bicicletas según el número de bicicletas
 * eléctricas que han recargado, en orden descendente.
 * Si tienen el mismo número, las ordena por su identificador.
 * @author DP Clasess
 * @version 2026.10.13
 */
public class ComparatorBikeStationNumerRecharged implements Comparator<BikeStation>
{
    /**
     * Compara dos estaciones según el número de bicicletas recargadas.
     * @param bs1 La primera estación que se va a comparar.
     * @param bs2 La segunda estación que se va a comparar.
     * @return Un número negativo, cero o positivo según el orden.
     */
    @Override
    public int compare(BikeStation bs1, BikeStation bs2) {
        // Primero se compara el número de bicicletas en orden decreciente.
        int resultado;

        resultado = Integer.compare(bs2.getNumberEVRecharged(),
                                    bs1.getNumberEVRecharged());

        if (resultado == 0) {
            resultado = bs1.getIdentificador().compareTo(bs2.getIdentificador());
        }

        return resultado;
    }
}