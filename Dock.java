import java.util.Set;
import java.util.LinkedHashSet;

/**
 * Modela una unidad de carga dentro de una BikeStation.
 * Registra sus capacidades de carga, su tarifa y las bicicletas
 * eléctricas que ha recargado.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @author Clases DP
 * @version 2026.10.13
 */
public abstract class Dock
{
    // ==================================================
    // ATRIBUTOS
    // ==================================================

    /**
     * Identificador único del dock.
     */
    private String idDock;

    /**
     * Velocidad de carga del dock, expresada en Wh.
     */
    private int chargingSpeed;

    /**
     * Tarifa aplicada por cada Wh cargado, expresada en euros.
     */
    private float chargingFee;

    /**
     * Conjunto de bicicletas eléctricas que han utilizado el dock.
     */
    private Set<ElectricBike> bikesRecharged;

    /**
     * Cantidad total de dinero recaudado por el dock.
     */
    private float amountCollected;

    /**
     * Indica si el dock está disponible para realizar una recarga.
     */
    private boolean free;
    /**
     * Compañia a la que pertenece el dock
     */
    private EBCompany company;


    // ==================================================
    // CONSTRUCTOR
    // ==================================================

    /**
     * Constructor de objetos de la clase Dock.
     *
     * @param id Identificador del dock. Debe tener 8 caracteres.
     * @param speed Velocidad de carga. Debe ser no negativa.
     * @param fee Tarifa de carga. Debe ser no negativa.
     * @throws IllegalArgumentException Si algún parámetro no es válido.
     */
    public Dock(String id, int speed, float fee,EBCompany company)
    {
        if (id == null || id.length() != 8) {
            throw new IllegalArgumentException(
                "Identificador introducido no válido: " + id);
        }

        if (speed < 0) {
            throw new IllegalArgumentException(
                "Velocidad no válida y negativa: " + speed);
        }

        if (fee < 0) {
            throw new IllegalArgumentException(
                "Tarifa no válida y negativa: " + fee);
        }
        if (!id.matches("[A-Za-z]{2}[0-9]{2}_[0-9]{3}")) {
         throw new IllegalArgumentException(
             "Identificador introducido no válido: " + id);
        }

        idDock = id;
        chargingSpeed = speed;
        chargingFee = fee;
        bikesRecharged = new LinkedHashSet<>();
        amountCollected = 0;
        free = true;
        this.company = company;
    }

    // ==================================================
    // GETTERS
    // ==================================================

    /**
     * Obtiene el identificador del dock.
     *
     * @return Identificador del dock.
     */
    public String getIdDock()
    {
        return idDock;
    }

    /**
     * Obtiene la velocidad de carga del dock.
     *
     * @return Velocidad de carga expresada en Wh.
     */
    public int getChargingSpeed()
    {
        return chargingSpeed;
    }

    /**
     * Obtiene la tarifa de carga del dock.
     *
     * @return Tarifa aplicada por cada Wh cargado.
     */
    public float getChargingFee()
    {
        return chargingFee;
    }

    /**
     * Comprueba si el dock está disponible.
     *
     * @return true si el dock está libre, false en caso contrario.
     */
    public boolean isFree()
    {
        return free;
    }

    /**
     * Obtiene el conjunto de bicicletas que han recargado en el dock.
     *
     * @return Conjunto de bicicletas recargadas.
     */
    public Set<ElectricBike> getBikesRecharged()
    {
        return bikesRecharged;
    }

    /**
     * Obtiene el número de bicicletas que han recargado en el dock.
     *
     * @return Número de bicicletas recargadas.
     */
    public int getNumerEVRecharged()
    {
        int recargas = bikesRecharged.size();
        return recargas;
    }
    /**
     * Devuelve la empresa a la que pertenece el dock.
    * @return La empresa del dock.
    */
    public EBCompany getCompany()
    {
    return company;
    }

    // ==================================================
    // MÉTODOS
    // ==================================================
    
    /**
    * Comprueba si una bicicleta eléctrica es compatible
    * con este dock.
    *
    * @param eb bicicleta eléctrica que se quiere cargar.
    * @return true si la bicicleta es compatible y false en caso contrario.
    */
    protected abstract boolean isCompatible(ElectricBike eb);
    /**
     * Calcula el precio de la recarga de una bicicleta eléctrica
     * en este dock.
    
    * @param wh cantidad de energía que se va a cargar.
    * @return precio total de la recarga.
    */
    protected abstract float calculateChargingCost(int wh);

    /**
     * Añade una bicicleta eléctrica al conjunto de bicicletas
     * que han realizado una recarga en este dock.
     *
     * @param eb Bicicleta eléctrica que ha utilizado el dock.
     */
    public void addElectricBike(ElectricBike eb)
    {
        if (eb != null) {
            bikesRecharged.add(eb);
        }
    }

    /**
     * Actualiza la cantidad total de dinero recaudado por el dock.
     *
     * @param amount Cantidad de dinero que se añade a la recaudación.
     */
    public void updateCollectedAmount(float amount)
    {
        amountCollected = amountCollected + amount;
    }

    /**
     * Ocupa el dock cuando una bicicleta realiza una recarga.
     */
    public void occupy()
    {
        free = false;
    }

    /**
     * Libera el dock para que pueda utilizarlo otra bicicleta.
     */
    public void release()
    {
        free = true;
    }

    /**
     * Realiza una recarga de la bicicleta eléctrica indicada.
     * Calcula el coste, actualiza la recaudación y registra la bicicleta.
     *
     * @param eb Bicicleta eléctrica que realiza la recarga.
     * @param wh Cantidad de energía cargada, expresada en Wh.
     * @return Coste total de la recarga en euros.
     */
    public final  float recharge(ElectricBike eb, int wh)
    {
          if (eb == null) {
        throw new NullPointerException("La bicicleta no puede ser null");
       }
 
          if (wh < 0) {
        throw new IllegalArgumentException("Los Wh no pueden ser negativos");
       }

          if (!isCompatible(eb)) {
        throw new IllegalArgumentException("Bicicleta no compatible con este dock");
       }
        float coste = calculateChargingCost(wh);

        updateCollectedAmount(coste);
        addElectricBike(eb);
        occupy();

        return coste;
    }

    // ==================================================
    // EQUALS Y HASHCODE
    // ==================================================

    /**
     * Comprueba si dos docks son iguales.
     * Dos docks son iguales si tienen el mismo identificador.
     *
     * @param otro Objeto con el que se compara este dock.
     * @return true si ambos docks tienen el mismo identificador,
     * false en caso contrario.
     */
    @Override
    public boolean equals(Object otro)
    {
        boolean resultado;

        if (this == otro) {
            resultado = true;
        } else if (otro == null) {
            resultado = false;
        } else if (!(otro instanceof Dock)) {
            resultado = false;
        } else {
            Dock otroDock = (Dock) otro;
            resultado = this.idDock.equals(otroDock.idDock);
        }

        return resultado;
    }

    /**
     * Calcula el código hash del dock a partir de su identificador.
     *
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
     * Devuelve una representación textual del dock con sus datos.
     *
     * @return Cadena con el identificador, velocidad, tarifa,
     * número de bicicletas recargadas y cantidad recaudada.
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