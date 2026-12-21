
import java.util.Comparator;

/**
 * Compara dos bicicletas eléctricas según el turno
 * en el que han llegado a su destino, en orden ascendente.
 *
 * Las bicicletas que todavía no han llegado se colocan
 * después de las que ya han llegado.
 *
 * @author DP Clasess
 * @version 2026.10.13
 */
public class ComparatorEBArrivingStep implements Comparator<ElectricBike>
{

    /**
     * Compara dos bicicletas eléctricas según su turno de llegada.
     *
     * @param eb1 primera bicicleta que se va a comparar
     * @param eb2 segunda bicicleta que se va a comparar
     * @return resultado de la comparación según el turno de llegada
     *         y el identificador de las bicicletas
     */
    @Override
    public int compare(ElectricBike eb1, ElectricBike eb2)
    {
        int resultado;

        // Se obtiene el turno de llegada de cada bicicleta.
        int turno1 = eb1.getArrivingStep();
        int turno2 = eb2.getArrivingStep();

        // Las bicicletas que no han llegado todavía (-1)
        // se colocan después de las que sí han llegado.
        if (turno1 == -1 && turno2 != -1) {
            resultado = 1;
        } else if (turno1 != -1 && turno2 == -1) {
            resultado = -1;
        } else {
            // Si ambas han llegado o ninguna ha llegado,
            // se comparan sus turnos.
            resultado = Integer.compare(turno1, turno2);
        }

        // Si tienen el mismo turno, se utiliza el identificador
        // para establecer un orden determinista.
        if (resultado == 0) {
            resultado = eb1.getIdBike().compareTo(eb2.getIdBike());
        }

        return resultado;
    }
}
