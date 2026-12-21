
import java.util.Set;
import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Collections;

/**
 * Modela una unidad de carga dentro de una BikeStation.
 * Registra sus capacidades de carga, su tarifa y las bicicletas
 * eléctricas que ha recargado.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @author Clases DP
 * @version 2026.10.13
 */
public abstract class Dock {

    /** Identificador único del dock. */
    private String idDock;

    /** Velocidad de carga del dock, expresada en Wh. */
    private int chargingSpeed;

    /** Tarifa aplicada por cada Wh cargado, expresada en euros. */
    private float chargingFee;

    /** Conjunto de bicicletas distintas que han utilizado el dock. */
    private Set<ElectricBike> bikesRecharged;

    /** Historial cronológico de todas las recargas realizadas. */
    private List<ElectricBike> rechargeHistory;

    /** Número total de recargas realizadas en este dock. */
    private int numberOfRecharges;

    /** Cantidad total de dinero recaudado por el dock. */
    private float amountCollected;

    /** Indica si el dock está disponible para realizar una recarga. */
    private boolean free;

    /** Empresa a la que pertenece el dock. */
    private EBCompany company;

    /**
     * Construye un dock y configura sus características iniciales.
     *
     * @param id Identificador del dock.
     * @param speed Velocidad de carga.
     * @param fee Tarifa de carga.
     * @param company Empresa a la que pertenece el dock.
     * @throws IllegalArgumentException Si algún parámetro no es válido.
     */
    public Dock(String id, int speed, float fee, EBCompany company) {

        // Se validan los datos antes de asignarlos.
        validarParametros(id, speed, fee);

        // Se guardan las características del dock.
        idDock = id;
        chargingSpeed = speed;
        chargingFee = fee;
        this.company = company;

        // Se inicializa el estado interno del dock.
        inicializarEstado();
    }

    /**
     * Comprueba que los parámetros del constructor sean válidos.
     *
     * @param id Identificador del dock.
     * @param speed Velocidad de carga.
     * @param fee Tarifa de carga.
     */
    private void validarParametros(String id, int speed, float fee) {

        // Cada dato se comprueba mediante su propio método.
        validarIdentificador(id);
        validarVelocidad(speed);
        validarTarifa(fee);
    }

    /**
     * Inicializa las estructuras y los valores iniciales del dock.
     */
    private void inicializarEstado() {

        // Se inicializan las colecciones que almacenan las recargas.
        bikesRecharged = new LinkedHashSet<>();
        rechargeHistory = new ArrayList<>();

        // El dock comienza sin recargas ni recaudación.
        numberOfRecharges = 0;
        amountCollected = 0;

        // Inicialmente, el dock está disponible.
        free = true;
    }

    /**
     * Comprueba que el identificador tenga el formato correcto.
     *
     * @param id Identificador que se desea comprobar.
     * @throws IllegalArgumentException Si el identificador no es válido.
     */
    private void validarIdentificador(String id) {

        // Se comprueba que el identificador siga el formato establecido.
        if (id == null || !id.matches("[A-Za-z]{2}[0-9]{2}_[0-9]{3}")) {
            throw new IllegalArgumentException(
                "Identificador introducido no válido: " + id);
        }
    }

    /**
     * Comprueba que la velocidad de carga no sea negativa.
     *
     * @param speed Velocidad que se desea comprobar.
     * @throws IllegalArgumentException Si la velocidad es negativa.
     */
    private void validarVelocidad(int speed) {

        // Una velocidad negativa no es válida.
        if (speed < 0) {
            throw new IllegalArgumentException(
                "Velocidad no válida y negativa: " + speed);
        }
    }

    /**
     * Comprueba que la tarifa de carga sea válida.
     *
     * @param fee Tarifa que se desea comprobar.
     * @throws IllegalArgumentException Si la tarifa es negativa o no es finita.
     */
    private void validarTarifa(float fee) {

        // Se evita aceptar tarifas negativas, infinitas o NaN.
        if (fee < 0 || Float.isNaN(fee) || Float.isInfinite(fee)) {
            throw new IllegalArgumentException(
                "Tarifa no válida: " + fee);
        }
    }

    /**
     * Comprueba que una bicicleta no sea null.
     *
     * @param eb Bicicleta que se quiere validar.
     * @throws NullPointerException Si la bicicleta es null.
     */
    private void validarBicicleta(ElectricBike eb) {

        // No se puede registrar una bicicleta inexistente.
        if (eb == null) {
            throw new NullPointerException(
                "La bicicleta no puede ser null");
        }
    }

    /**
     * Comprueba que la cantidad de energía no sea negativa.
     *
     * @param wh Energía que se quiere validar.
     * @throws IllegalArgumentException Si la energía es negativa.
     */
    private void validarEnergia(int wh) {

        // La cantidad de energía debe ser cero o positiva.
        if (wh < 0) {
            throw new IllegalArgumentException(
                "Los Wh no pueden ser negativos");
        }
    }

    /**
     * Comprueba que una cantidad monetaria sea válida.
     *
     * @param amount Cantidad que se quiere validar.
     * @throws IllegalArgumentException Si la cantidad no es válida.
     */
    private void validarCantidad(float amount) {

        // Se impiden cantidades negativas o valores no finitos.
        if (amount < 0 || Float.isNaN(amount)
                || Float.isInfinite(amount)) {
            throw new IllegalArgumentException(
                "La cantidad no es válida: " + amount);
        }
    }

    /**
     * Obtiene el identificador del dock.
     *
     * @return Identificador del dock.
     */
    public String getIdDock() {

        // Se devuelve el identificador.
        String resultado = idDock;
        return resultado;
    }

    /**
     * Obtiene la velocidad de carga del dock.
     *
     * @return Velocidad de carga expresada en Wh.
     */
    public int getChargingSpeed() {

        // Se devuelve la velocidad de carga.
        int resultado = chargingSpeed;
        return resultado;
    }

    /**
     * Obtiene la tarifa de carga del dock.
     *
     * @return Tarifa aplicada por cada Wh cargado.
     */
    public float getChargingFee() {

        // Se devuelve la tarifa configurada.
        float resultado = chargingFee;
        return resultado;
    }

    /**
     * Comprueba si el dock está disponible.
     *
     * @return true si el dock está libre, false en caso contrario.
     */
    public boolean isFree() {

        // Se devuelve el estado de disponibilidad.
        boolean resultado = free;
        return resultado;
    }

    /**
     * Obtiene el conjunto de bicicletas distintas que han recargado.
     *
     * @return Conjunto no modificable de bicicletas recargadas.
     */
    public Set<ElectricBike> getBikesRecharged() {

        // Se devuelve una vista no modificable del conjunto interno.
        Set<ElectricBike> resultado =
            Collections.unmodifiableSet(bikesRecharged);

        return resultado;
    }

    /**
     * Obtiene el historial cronológico de todas las recargas.
     *
     * @return Lista no modificable con una entrada por cada recarga.
     */
    public List<ElectricBike> getRechargeHistory() {

        // Se protege la lista interna frente a modificaciones externas.
        List<ElectricBike> resultado =
            Collections.unmodifiableList(rechargeHistory);

        return resultado;
    }

    /**
     * Obtiene el número total de recargas realizadas en el dock.
     *
     * @return Número total de recargas.
     */
    public int getNumerEVRecharged() {

        // Se devuelve el contador de recargas.
        int resultado = numberOfRecharges;
        return resultado;
    }

    /**
     * Devuelve la empresa a la que pertenece el dock.
     *
     * @return La empresa del dock.
     */
    public EBCompany getCompany() {

        // Se devuelve la empresa propietaria.
        EBCompany resultado = company;
        return resultado;
    }

    /**
     * Obtiene la cantidad total recaudada por el dock.
     *
     * @return Dinero recaudado.
     */
    public float getAmountCollected() {

        // Se devuelve la recaudación acumulada.
        float resultado = amountCollected;
        return resultado;
    }

    /**
     * Comprueba si una bicicleta eléctrica es compatible con este dock.
     *
     * @param eb Bicicleta eléctrica que se quiere cargar.
     * @return true si la bicicleta es compatible.
     */
    protected abstract boolean isCompatible(ElectricBike eb);

    /**
     * Calcula el precio de una recarga de una bicicleta eléctrica.
     *
     * @param wh Cantidad de energía que se va a cargar.
     * @return Precio total de la recarga.
     */
    protected abstract float calculateChargingCost(int wh);

    /**
     * Añade una bicicleta al conjunto y al historial de recargas.
     *
     * Cada llamada representa una recarga, aunque la bicicleta
     * ya estuviera registrada anteriormente.
     *
     * @param eb Bicicleta eléctrica que ha utilizado el dock.
     * @throws NullPointerException Si la bicicleta es null.
     */
    public void addElectricBike(ElectricBike eb) {

        // Se comprueba que la bicicleta sea válida.
        validarBicicleta(eb);

        // El conjunto conserva únicamente las bicicletas distintas.
        bikesRecharged.add(eb);

        // La lista conserva todas las recargas, incluidas las repetidas.
        rechargeHistory.add(eb);

        // Se incrementa el contador de recargas realizadas.
        numberOfRecharges++;
    }

    /**
     * Actualiza la cantidad total de dinero recaudado por el dock.
     *
     * @param amount Cantidad de dinero que se añade a la recaudación.
     * @throws IllegalArgumentException Si la cantidad no es válida.
     */
    public void updateCollectedAmount(float amount) {

        // Se valida la cantidad que se va a sumar.
        validarCantidad(amount);

        // Se acumula el importe en la recaudación.
        amountCollected = amountCollected + amount;
    }

    /**
     * Ocupa el dock cuando una bicicleta realiza una recarga.
     */
    public void occupy() {

        // Se marca el dock como no disponible.
        free = false;
    }

    /**
     * Libera el dock para que pueda utilizarlo otra bicicleta.
     */
    public void release() {

        // Se marca el dock como disponible.
        free = true;
    }

    /**
     * Comprueba si la bicicleta puede realizar una recarga en este dock.
     *
     * @param eb Bicicleta que quiere recargar.
     * @throws IllegalArgumentException Si la bicicleta no es compatible.
     */
    private void validarCompatibilidad(ElectricBike eb) {

        // Se utiliza la implementación concreta de compatibilidad.
        if (!isCompatible(eb)) {
            throw new IllegalArgumentException(
                "Bicicleta no compatible con este dock");
        }
    }

    /**
     * Calcula el coste de una recarga y comprueba que sea válido.
     *
     * @param wh Cantidad de energía que se va a cargar.
     * @return Coste calculado de la recarga.
     */
    private float calcularCosteValidado(int wh) {

        // Se delega el cálculo en la implementación concreta del dock.
        float resultado = calculateChargingCost(wh);

        // Se comprueba que el coste obtenido sea válido.
        validarCantidad(resultado);

        return resultado;
    }

    /**
     * Realiza una recarga de la bicicleta eléctrica indicada.
     *
     * @param eb Bicicleta eléctrica que realiza la recarga.
     * @param wh Cantidad de energía cargada, expresada en Wh.
     * @return Coste total de la recarga en euros.
     */
    public final float recharge(ElectricBike eb, int wh) {

        // Se validan los datos recibidos.
        validarBicicleta(eb);
        validarEnergia(wh);

        // Se comprueba que el dock admita esa bicicleta.
        validarCompatibilidad(eb);

        // Se calcula el coste de la recarga.
        float coste = calcularCosteValidado(wh);

        // Se actualiza la recaudación del dock.
        updateCollectedAmount(coste);

        // Se registra la bicicleta y se contabiliza esta recarga.
        addElectricBike(eb);

        // Se notifica a la empresa cada recarga realizada.
        company.notifyRecharge(this, eb);

        // Se marca el dock como ocupado.
        occupy();

        // Se devuelve el coste para que la bicicleta también lo registre.
        float resultado = coste;
        return resultado;
    }

    /**
     * Comprueba si dos docks son iguales.
     *
     * @param otro Objeto con el que se compara este dock.
     * @return true si ambos docks tienen el mismo identificador.
     */
    @Override
    public boolean equals(Object otro) {

        // Se prepara el resultado de la comparación.
        boolean resultado;

        if (this == otro) {

            // Una referencia siempre es igual a sí misma.
            resultado = true;

        } else if (otro == null) {

            // Un dock no puede ser igual a null.
            resultado = false;

        } else if (!(otro instanceof Dock)) {

            // Solo se comparan objetos de tipo Dock.
            resultado = false;

        } else {

            // Se convierte el objeto para acceder a su identificador.
            Dock otroDock = (Dock) otro;

            // La igualdad depende del identificador único.
            resultado = idDock.equals(otroDock.idDock);
        }

        return resultado;
    }

    /**
     * Calcula el código hash del dock a partir de su identificador.
     *
     * @return Código hash del identificador del dock.
     */
    @Override
    public int hashCode() {

        // Se utiliza el mismo atributo que determina la igualdad.
        int resultado = idDock.hashCode();
        return resultado;
    }

    /**
     * Devuelve una representación textual del dock con sus datos.
     *
     * @return Cadena con los datos principales del dock.
     */
    @Override
    public String toString() {

        // Se construye el texto utilizando los getters de la clase.
        String resultado = "(Dock: " + getIdDock() + ", "
            + getChargingSpeed() + "wh, "
            + getChargingFee() + "€, "
            + getNumerEVRecharged() + ", "
            + amountCollected + "€)";

        return resultado;
    }
}
