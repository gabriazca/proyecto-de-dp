import java.util.Set;
import java.util.LinkedHashSet;

/**
 * Modela una unidad de carga dentro de una {@link BikeStation}.
 * Registra sus capacidades de carga, su tarifa y las bicicletas
 * eléctricas que ha recargado.
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @author DP classes
 * @version 2026.10.13
 */
public class Dock
{
    // ==================================================
    // ATRIBUTOS
    // ==================================================

    /**
     * Identificador único del dock, compuesto por 7 caracteres.
     */
    private String idDock;

    /**
     * Velocidad de carga del dock, expresada en Wh.
     */
    private int chargingSpeed;

    /**
     * Tarifa de carga del dock, expresada en euros.
     */
    private float chargingFee;

    /**
     * Conjunto de bicicletas eléctricas que han sido recargadas
     * en el dock. Se mantiene el orden de llegada de las bicicletas.
     */
    private Set<ElectricBike> bikesRecharged;

    /**
     * Cantidad total de dinero recaudado por el dock, expresada en euros.
     */
    private float amountCollected;

    /**
     * Indica si el dock está libre para recargar una bicicleta.
     */
    private boolean free;

    // ==================================================
    // CONSTRUCTOR
    // ==================================================

    /**
     * Constructor de objetos de la clase Dock.
     *
     * @param id Identificador del dock.
     * @param speed Velocidad de carga del dock.
     * @param fee Tarifa de carga del dock.
     * @throws IllegalArgumentException Si el identificador es null o no tiene 7 caracteres.
     * @throws IllegalArgumentException Si la velocidad de carga es negativa.
     * @throws IllegalArgumentException Si la tarifa de carga es negativa.
     */
    public Dock(String id, int speed, float fee)
    {
        // Se comprueba que el identificador tenga una longitud válida.
        if (id == null || id.length() != 7) {
            throw new IllegalArgumentException(
                "Identificador introducido no válido: " + id);
        }

        // Se comprueba que la velocidad de carga no sea negativa.
        if (speed < 0) {
            throw new IllegalArgumentException(
                "Velocidad no válida y negativa: " + speed);
        }

        // Se comprueba que la tarifa no sea negativa.
        if (fee < 0) {
            throw new IllegalArgumentException(
                "Tarifa no válida y negativa: " + fee);
        }

        idDock = id;
        chargingSpeed = speed;
        chargingFee = fee;

        // Se inicializa la colección y los valores de recaudación y disponibilidad.
        bikesRecharged = new LinkedHashSet<>();
        amountCollected = 0;
        free = true;
    }

    // ==================================================
    // GETTERS
    // ==================================================

    /**
     * Devuelve el identificador único del dock.
     * @return El identificador del dock.
     */
    public String getIdDock()
    {
        return idDock;
    }

    /**
     * Devuelve la velocidad de carga del dock, expresada en Wh.
     * @return La velocidad de carga del dock.
     */
    public int getChargingSpeed()
    {
        return chargingSpeed;
    }

    /**
     * Devuelve la tarifa de carga del dock, expresada en euros.
     * @return La tarifa de carga del dock.
     */
    public float getChargingFee()
    {
        return chargingFee;
    }

    /**
     * Devuelve si el dock está libre para recargar una bicicleta.
     * @return true si el dock está libre, false si está ocupado.
     */
    public boolean isFree()
    {
        return free;
    }

    /**
     * Devuelve el número total de bicicletas eléctricas
     * que han sido recargadas en este dock.
     * @return El número total de bicicletas eléctricas recargadas.
     */
    public int getNumerEVRecharged()
    {
        // El tamaño de la colección indica cuántas bicicletas ha recargado.
        int recargas = bikesRecharged.size();

        return recargas;
    }

    // ==================================================
    // MÉTODOS
    // ==================================================

    /**
     * Añade una nueva bicicleta eléctrica a la colección
     * de bicicletas cargadas.
     * @param eb La bicicleta eléctrica que se va a añadir.
     */
    public void addElectricBike(ElectricBike eb)
    {
        // Solo se añaden bicicletas que no sean nulas.
        if (eb != null) {
            bikesRecharged.add(eb);
        }
    }

    /**
     * Actualiza la cantidad de dinero recaudado por el dock.
     * @param amount La cantidad que se va a añadir a lo recaudado.
     */
    public void updateCollectedAmount(float amount)
    {
        // Se acumula el importe de la nueva recarga.
        amountCollected = amountCollected + amount;
    }

    /**
     * Simula el proceso de carga de una bicicleta eléctrica.
     * Aumenta la cantidad de dinero recaudado y registra
     * la bicicleta como recargada.
     *
     * @param eb Bicicleta eléctrica que se recarga.
     * @param wh Cantidad de energía que se carga.
     * @return La cantidad cobrada por la recarga.
     */
    public float recharge(ElectricBike eb, int wh)
    {
        // Se calcula el coste de la energía cargada.
        float coste = wh * chargingFee;

        // Se actualiza la recaudación y se registra la bicicleta.
        updateCollectedAmount(coste);
        addElectricBike(eb);

        return coste;
    }

    // ==================================================
    // EQUALS Y HASHCODE
    // ==================================================

    /**
     * Comprueba si dos docks son iguales.
     * Dos docks son iguales si tienen el mismo identificador.
     * @param otro Objeto con el que se compara este dock.
     * @return true si ambos docks tienen el mismo identificador,
     * false en caso contrario.
     */
    @Override
    public boolean equals(Object otro)
    {
        boolean resultado;

        // Si ambos objetos son el mismo, son iguales.
        if (this == otro) {
            resultado = true;
        } else if (otro == null) {
            resultado = false;
        } else if (!(otro instanceof Dock)) {
            resultado = false;
        } else {
            // Se convierte el objeto para acceder a su identificador.
            Dock otroDock = (Dock) otro;

            // Se comprueba si ambos docks tienen el mismo identificador.
            resultado = this.idDock.equals(otroDock.idDock);
        }

        return resultado;
    }

    /**
     * Calcula el código hash del dock a partir de su identificador.
     * @return Código hash del identificador del dock.
     */
    @Override
    public int hashCode()
    {
        return idDock.hashCode();
    }

    // ==================================================
    // TOSTRING
    // ==================================================

    /**
     * Devuelve una representación textual del dock, incluyendo
     * su identificador, velocidad, tarifa y número de bicicletas
     * eléctricas recargadas.
     *
     * @return Una representación textual del dock.
     */
    @Override
    public String toString()
    {
        return "(Dock: " + getIdDock() + ", "
            + getChargingSpeed() + "wh, "
            + getChargingFee() + "€, "
            + getNumerEVRecharged() + ", "
            + amountCollected + "€)";
    }
}