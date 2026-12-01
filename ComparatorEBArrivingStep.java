import java.util.*;

/**
 * Compara dos objetos {@link ElectricBike} según el turno
 * en el que han llegado a su destino, en orden ascendente.
 * @author DP Clasess
 * @version 2026.10.13
 */
public class ComparatorEBArrivingStep implements Comparator<ElectricBike>
{
    /**
     * Compara dos bicicletas eléctricas según su turno de llegada.
     * @param eb1 La primera bicicleta que se va a comparar.
     * @param eb2 La segunda bicicleta que se va a comparar.
     * @return Un número negativo, cero o positivo según el orden
     * de sus turnos de llegada.
     */
  @Override
public int compare(ElectricBike eb1, ElectricBike eb2) {
    int resultado;

    if (eb1.getArrivingStep() == -1 && eb2.getArrivingStep() != -1) {
        resultado = 1;
    } else if (eb1.getArrivingStep() != -1 && eb2.getArrivingStep() == -1) {
        resultado = -1;
    } else {
        resultado = Integer.compare(eb1.getArrivingStep(), eb2.getArrivingStep());
    }

    if (resultado == 0) {
        resultado = eb1.getIdBike().compareTo(eb2.getIdBike());
    }

    return resultado;
}
}