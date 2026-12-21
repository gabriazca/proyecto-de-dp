
import java.util.Comparator;

/**
 * Compara dos bicicletas eléctricas según su identificador
 * en orden ascendente.
 *
 * @author DP Clasess
 * @version 2026.10.13
 */
public class ComparatorEBPlate implements Comparator<ElectricBike>
{

    /**
     * Compara dos bicicletas eléctricas según sus identificadores.
     *
     * @param eb1 primera bicicleta que se va a comparar
     * @param eb2 segunda bicicleta que se va a comparar
     * @return resultado negativo, cero o positivo según
     *         el orden de sus identificadores
     */
    @Override
    public int compare(ElectricBike eb1, ElectricBike eb2)
    {
        // Se comparan los identificadores en orden ascendente.
        int resultado = eb1.getIdBike().compareTo(eb2.getIdBike());

        return resultado;
    }
}
