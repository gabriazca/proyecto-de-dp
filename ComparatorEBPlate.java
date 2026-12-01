import java.util.*;

/**
 * Compara dos objetos {@link ElectricBike} según su identificador
 * en orden ascendente.
 * @author DP Clasess
 * @version 2026.10.13
 */
public class ComparatorEBPlate implements Comparator<ElectricBike>
{
    /**
     * Compara dos bicicletas eléctricas según sus identificadores.
     * @param eb1 La primera bicicleta que se va a comparar.
     * @param eb2 La segunda bicicleta que se va a comparar.
     * @return Un número negativo, cero o positivo según el orden
     * de sus identificadores.
     */
@Override
    public int compare(ElectricBike eb1, ElectricBike eb2) {
       int resultado = eb1.getIdBike().compareTo(eb2.getIdBike());
       return resultado;
    }
}