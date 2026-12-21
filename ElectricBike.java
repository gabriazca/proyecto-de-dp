
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Modela una bicicleta eléctrica que funciona dentro de la simulación.
 * La bicicleta puede desplazarse hacia un destino y realizar recargas
 * cuando su batería no es suficiente.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026.12.19
 */
public class ElectricBike {

    /**
     * Energía consumida por la bicicleta en cada paso de movimiento (Wh).
     */
    protected static final int MOVING_COST = 5;

    /**
     * Estrategia utilizada para elegir una estación de recarga.
     */
    private RechargingStrategy rechargingStrategy;

    /**
     * Identificador único de la bicicleta eléctrica.
     */
    private String idBike;

    /**
     * Empresa a la que pertenece la bicicleta.
     */
    private EBCompany company;

    /**
     * Ubicación actual de la bicicleta.
     */
    private Location location;

    /**
     * Ubicación del destino final de la bicicleta.
     */
    private Location targetLocation;

    /**
     * Ubicación de la estación intermedia de recarga.
     */
    private Location rechargingLocation;

    /**
     * Número de turnos que la bicicleta permanece parada.
     */
    private int idleCount;

    /**
     * Capacidad máxima de la batería, expresada en Wh.
     */
    private int batteryCapacity;

    /**
     * Nivel actual de energía de la batería, expresado en Wh.
     */
    private int batteryLevel;

    /**
     * Cantidad total de energía cargada, expresada en Wh.
     */
    private int wsCharged;

    /**
     * Número total de recargas realizadas.
     */
    private int chargesCount;

    /**
     * Coste total acumulado de las recargas.
     */
    private float chargestCost;

    /**
     * Conjunto de docks distintos en los que la bicicleta ha recargado.
     * Se conserva para mantener la compatibilidad con el proyecto.
     */
    private Set<Dock> docks;

    /**
     * Historial ordenado de todos los docks utilizados en las recargas.
     * Permite registrar varias recargas en un mismo dock.
     */
    private List<Dock> rechargeHistory;

    /**
     * Turno en el que la bicicleta llega al destino final.
     * Vale -1 si todavía no ha llegado.
     */
    private int arrivingStep;

    /**
     * Construye una bicicleta eléctrica e inicializa sus atributos.
     *
     * @param company Empresa a la que pertenece la bicicleta.
     * @param location Ubicación inicial.
     * @param targetLocation Destino final.
     * @param id Identificador de la bicicleta.
     * @param batteryCapacity Capacidad máxima de la batería.
     * @throws NullPointerException Si algún parámetro obligatorio es null.
     * @throws IllegalArgumentException Si la capacidad es negativa.
     */
    public ElectricBike(EBCompany company, Location location,
                        Location targetLocation, String id,
                        int batteryCapacity) {

        // Se comprueban los parámetros obligatorios.
        validarParametros(company, location, targetLocation, id);

        // Se valida la capacidad antes de guardar el estado.
        validarCapacidadBateria(batteryCapacity);

        // Se almacenan los datos principales.
        this.idBike = id;
        this.company = company;
        this.location = location;
        this.targetLocation = targetLocation;
        this.batteryCapacity = batteryCapacity;

        // Se inicializan los contadores y las colecciones.
        inicializarEstado();
    }

    /**
     * Comprueba que los parámetros obligatorios del constructor no sean null.
     *
     * @param company Empresa de la bicicleta.
     * @param location Ubicación inicial.
     * @param targetLocation Destino final.
     * @param id Identificador.
     */
    private void validarParametros(EBCompany company, Location location,
                                   Location targetLocation, String id) {

        // Todos estos parámetros son necesarios para crear la bicicleta.
        if (company == null || location == null
                || targetLocation == null || id == null) {
            throw new NullPointerException(
                "Ningún valor puede ser null");
        }
    }

    /**
     * Comprueba que la capacidad de la batería no sea negativa.
     *
     * @param batteryCapacity Capacidad que se quiere comprobar.
     */
    private void validarCapacidadBateria(int batteryCapacity) {

        // Una batería no puede tener una capacidad negativa.
        if (batteryCapacity < 0) {
            throw new IllegalArgumentException(
                "La capacidad de la batería no puede ser negativa");
        }
    }

    /**
     * Inicializa los contadores, la batería y las colecciones.
     */
    private void inicializarEstado() {

        // La bicicleta comienza con la batería completamente cargada.
        batteryLevel = batteryCapacity;

        // Se inicializan los contadores de actividad y recarga.
        idleCount = 0;
        wsCharged = 0;
        chargesCount = 0;
        chargestCost = 0;

        // Todavía no se ha registrado la llegada al destino.
        arrivingStep = -1;

        // Se inicializan las colecciones de docks.
        docks = new LinkedHashSet<>();
        rechargeHistory = new ArrayList<>();

        // Inicialmente no hay ninguna parada de recarga asignada.
        rechargingLocation = null;
    }

    /**
     * Obtiene el identificador de la bicicleta.
     *
     * @return Identificador de la bicicleta.
     */
    public String getIdBike() {

        // Se devuelve el identificador almacenado.
        String resultado = idBike;
        return resultado;
    }

    /**
     * Obtiene la compañía propietaria de la bicicleta.
     *
     * @return compañía asociada.
     */
    public EBCompany getCompany() {
        return company;
    }

    /**
     * Obtiene la ubicación actual de la bicicleta.
     *
     * @return ubicación actual.
     */
    public Location getLocation() {
        return location;
    }

    /**
     * Obtiene el nivel actual de batería.
     *
     * @return energía disponible en Wh.
     */
    public int getBatteryLevel() {
        return batteryLevel;
    }

    /**
     * Obtiene la capacidad máxima de la batería.
     *
     * @return capacidad en Wh.
     */
    public int getBatteryCapacity() {
        return batteryCapacity;
    }

    /**
     * Elimina la parada de recarga previamente calculada.
     * Se utiliza cuando una estrategia vuelve a calcular la ruta.
     */
    public void clearRechargingLocation() {
        rechargingLocation = null;
    }

    /**
     * Obtiene el turno de llegada al destino final.
     *
     * @return Turno de llegada o -1 si todavía no ha llegado.
     */
    public int getArrivingStep() {

        // Se devuelve el turno registrado.
        int resultado = arrivingStep;
        return resultado;
    }

    /**
     * Obtiene el número de recargas realizadas.
     *
     * @return Número total de recargas.
     */
    public int getChargesCount() {

        // Se devuelve el contador de recargas.
        int resultado = chargesCount;
        return resultado;
    }

    /**
     * Obtiene la energía total cargada.
     *
     * @return Energía cargada en Wh.
     */
    public int getWsCharged() {

        // Se devuelve la energía acumulada.
        int resultado = wsCharged;
        return resultado;
    }

    /**
     * Obtiene el coste total de las recargas.
     *
     * @return Coste acumulado.
     */
    public float getChargestCost() {

        // Se devuelve el coste registrado.
        float resultado = chargestCost;
        return resultado;
    }

    /**
     * Obtiene los docks distintos utilizados por la bicicleta.
     *
     * @return Conjunto no modificable de docks utilizados.
     */
    public Set<Dock> getDocks() {

        // Se protege la colección interna frente a modificaciones externas.
        Set<Dock> resultado = Collections.unmodifiableSet(docks);
        return resultado;
    }

    /**
     * Obtiene el historial ordenado de todas las recargas.
     *
     * @return Lista no modificable con los docks utilizados en orden.
     */
    public List<Dock> getRechargeHistory() {

        // Se expone una vista no modificable del historial.
        List<Dock> resultado =
            Collections.unmodifiableList(rechargeHistory);
        return resultado;
    }

    /**
     * Obtiene el destino final de la bicicleta.
     *
     * @return Ubicación del destino final.
     */
    public Location getTargetLocation() {

        // Se devuelve el destino final.
        Location resultado = targetLocation;
        return resultado;
    }

    /**
     * Obtiene la ubicación de la próxima estación de recarga.
     *
     * @return Ubicación de recarga o null si no hay parada asignada.
     */
    public Location getRechargingLocation() {

        // Se devuelve la ubicación de recarga.
        Location resultado = rechargingLocation;
        return resultado;
    }

    /**
     * Construye una representación textual de la ruta planificada.
     *
     * @return Cadena con la ubicación actual, la parada de recarga
     * y el destino final.
     */
    public String getStringRoute() {

        // Se comienza la ruta con la ubicación actual.
        String resultado = location + " , ";

        // Se añade la parada solo si todavía está por visitar.
        if (rechargingLocation != null
                && !rechargingLocation.equals(location)) {
            resultado = resultado + rechargingLocation + " , ";
        }

        // Se añade el destino final.
        resultado = resultado + targetLocation;

        return resultado;
    }

    /**
     * Establece la ubicación de la próxima estación de recarga.
     *
     * @param location Ubicación de la estación de recarga.
     * @throws NullPointerException Si la ubicación es null.
     */
    public void setRechargingLocation(Location location) {

        // Se comprueba que la ubicación recibida sea válida.
        validarUbicacion(location);

        // Se guarda la nueva ubicación de recarga.
        rechargingLocation = location;
    }

    /**
     * Establece la ubicación actual de la bicicleta.
     *
     * @param location Nueva ubicación.
     * @throws NullPointerException Si la ubicación es null.
     */
    public void setLocation(Location location) {

        // Se valida la nueva ubicación antes de modificar el atributo.
        validarUbicacion(location);

        // Se actualiza la ubicación actual.
        this.location = location;
    }

    /**
     * Establece el destino final de la bicicleta.
     *
     * @param location Nueva ubicación de destino.
     * @throws NullPointerException Si la ubicación es null.
     */
    public void setTargetLocation(Location location) {

        // Se valida el destino antes de guardarlo.
        validarUbicacion(location);

        // Se actualiza el destino final.
        targetLocation = location;
    }

    /**
     * Comprueba que una ubicación no sea null.
     *
     * @param location Ubicación que se quiere validar.
     */
    private void validarUbicacion(Location location) {

        // Se evita guardar ubicaciones inexistentes.
        if (location == null) {
            throw new NullPointerException(
                "El valor no puede ser null");
        }
    }

    /**
     * Asigna la estrategia que utilizará la bicicleta para recargarse.
     *
     * @param rechargingStrategy Estrategia de recarga.
     * @throws IllegalArgumentException Si la estrategia es null.
     */
    public void setRechargingStrategy(
            RechargingStrategy rechargingStrategy) {

        // Se comprueba que se haya proporcionado una estrategia.
        if (rechargingStrategy == null) {
            throw new IllegalArgumentException(
                "La estrategia de recarga no puede ser null.");
        }

        // Se guarda la estrategia para utilizarla posteriormente.
        this.rechargingStrategy = rechargingStrategy;
    }

    /**
     * Calcula la distancia hasta el siguiente destino de la bicicleta.
     *
     * @return Distancia hasta la estación de recarga o el destino final.
     */
    public int distanceToTheTargetLocation() {

        // Se obtiene el destino al que debe dirigirse actualmente.
        Location destino = obtenerDestinoActual();

        // Se calcula la distancia hasta ese destino.
        int resultado = location.distancia(destino);

        return resultado;
    }

    /**
     * Calcula la distancia desde la posición actual hasta el destino
     * inmediato de la ruta (estación de recarga o destino final).
     * Alias en inglés del método {@link #distanceToTheTargetLocation()}.
     *
     * @return distancia de Chebyshev hasta el destino inmediato
     */
    public int distanceToTargetLocation()
    {
        return distanceToTheTargetLocation();
    }

    /**
     * Obtiene el destino al que debe dirigirse la bicicleta.
     *
     * @return Estación de recarga si existe; en caso contrario,
     * el destino final.
     */
    private Location obtenerDestinoActual() {

        // Por defecto, el destino es el destino final.
        Location resultado = targetLocation;

        // Si hay una parada de recarga, se utiliza como destino inmediato.
        if (rechargingLocation != null) {
            resultado = rechargingLocation;
        }

        return resultado;
    }

    /**
     * Comprueba si la batería permite llegar al destino final.
     *
     * @return true si hay energía suficiente; false en caso contrario.
     */
    public boolean enoughBattery() {

        // Se calcula la distancia hasta el destino final.
        int pasos = location.distancia(targetLocation);

        // Se calcula la energía necesaria para recorrer esa distancia.
        int energiaNecesaria = pasos * MOVING_COST;

        // Se compara la energía necesaria con la batería disponible.
        boolean resultado = energiaNecesaria <= batteryLevel;

        return resultado;
    }

    /**
     * Incrementa el número de recargas realizadas.
     */
    public void incrementCharges() {

        // Se suma una recarga al contador.
        chargesCount++;
    }

    /**
     * Añade al coste total el coste de la energía necesaria para llenar
     * la batería utilizando el dock indicado.
     *
     * @param docks Dock que proporciona la energía.
     */
    public void incrementChargesCost(Dock docks) {

        // Se calcula la energía que falta para llenar la batería.
        int wh = batteryCapacity - batteryLevel;

        // Se calcula y acumula el coste de esa energía.
        chargestCost = chargestCost + (wh * docks.getChargingFee());
    }

    /**
     * Reduce la batería según el coste energético de un movimiento.
     * Impide que el nivel de batería sea negativo.
     */
    public void reduceBatteryLevel() {

        // Solo se consume energía si todavía queda batería.
        if (batteryLevel > 0) {
            batteryLevel = batteryLevel - MOVING_COST;

            // Si el consumo supera la energía disponible, se deja a cero.
            if (batteryLevel < 0) {
                batteryLevel = 0;
            }
        } else {
            // La batería nunca puede tener un valor inferior a cero.
            batteryLevel = 0;
        }
    }

    /**
     * Calcula la estación de recarga que debe visitar la bicicleta.
     *
     * @throws IllegalStateException Si no se ha asignado una estrategia.
     */
    public void calculateRechargingPosition() {

        // Se comprueba que exista una estrategia de recarga.
        if (rechargingStrategy == null) {
            throw new IllegalStateException(
                "La bicicleta no tiene una estrategia de recarga asignada.");
        }

        // La estrategia decide qué estación debe visitar la bicicleta.
        rechargingStrategy.calculateRechargingPosition(this);
    }

    /**
     * Calcula la ruta que debe seguir la bicicleta.
     * Si tiene batería suficiente, elimina la parada de recarga.
     * Si no, solicita una estación a la estrategia asignada.
     */
    public void calculateRoute() {

        // Se comprueba si la batería permite llegar al destino final.
        if (enoughBattery()) {

            // No hace falta parar a recargar.
            rechargingLocation = null;

        } else {

            // Se busca una estación intermedia para poder continuar.
            calculateRechargingPosition();
        }
    }

    /**
     * Busca un dock libre en la estación correspondiente a la ubicación
     * de recarga actual.
     *
     * @return Dock libre o null si no existe estación o no hay docks libres.
     */
    private Dock obtenerDockLibre() {

        // Se localiza la estación asociada a la ubicación de recarga.
        BikeStation station = company.getBikeStation(rechargingLocation);

        // Inicialmente no se dispone de ningún dock.
        Dock resultado = null;

        // Si existe la estación, se solicita un dock libre.
        if (station != null) {
            resultado = station.getDockLibre();
        }

        return resultado;
    }

    /**
     * Actualiza los datos de energía, recargas y coste después
     * de realizar una recarga.
     *
     * @param whCargados Energía suministrada a la bicicleta.
     * @param coste Coste de la recarga.
     */
    protected final void actualizarDatosRecarga(int whCargados, float coste) {

        // Se registra la energía que se ha cargado.
        wsCharged = wsCharged + whCargados;

        // Se incrementa el número de recargas realizadas.
        incrementCharges();

        // Se acumula el coste de la operación.
        chargestCost = chargestCost + coste;

        // La batería queda completamente cargada.
        batteryLevel = batteryCapacity;
    }

    /**
     * Registra el dock utilizado en las dos colecciones.
     *
     * @param dock Dock donde se ha realizado la recarga.
     */
    /**
     * Incrementa el contador de turnos de espera de una subclase.
     */
    protected final void incrementarIdleCount() {
        idleCount++;
    }

    /**
     * Registra el turno de llegada al destino final.
     *
     * @param step turno de llegada.
     */
    protected final void registrarLlegada(int step) {
        arrivingStep = step;
    }

    protected void registrarDockUtilizado(Dock dock) {

        // El conjunto conserva los docks distintos utilizados.
        docks.add(dock);

        // La lista conserva todas las recargas y su orden.
        rechargeHistory.add(dock);
    }

    /**
     * Realiza una recarga cuando la bicicleta llega a una estación.
     * Registra el dock utilizado, actualiza los datos de la batería
     * y calcula de nuevo la ruta.
     */
    public void recharge() {

        // Se busca un dock disponible en la estación de recarga.
        Dock dockLibre = obtenerDockLibre();

        // Solo se realiza la operación si se ha encontrado un dock.
        if (dockLibre != null) {

            // Se calcula la energía que necesita la bicicleta.
            int whCargados = batteryCapacity - batteryLevel;

            // Se registra el dock utilizado y su posición en el historial.
            registrarDockUtilizado(dockLibre);

            // El dock realiza la recarga y devuelve su coste.
            float coste = dockLibre.recharge(this, whCargados);

            // Se actualizan los datos de la bicicleta.
            actualizarDatosRecarga(whCargados, coste);

            // Se libera el dock para que pueda utilizarse de nuevo.
            dockLibre.release();

            // Se vuelve a calcular la ruta con la batería cargada.
            calculateRoute();
        }
    }

    /**
     * Comprueba si la bicicleta debe permanecer parada durante el turno.
     *
     * @return true si está en el destino final o en la estación de recarga.
     */
    private boolean debeEsperar() {

        // Se comprueba si ya se ha alcanzado el destino final.
        boolean resultado = location.equals(targetLocation);

        // También debe esperar si ya está en la estación de recarga.
        if (!resultado && rechargingLocation != null) {
            resultado = location.equals(rechargingLocation);
        }

        return resultado;
    }

    /**
     * Avanza la bicicleta una posición hacia su destino actual
     * y descuenta el consumo correspondiente a ese movimiento.
     */
    private void avanzarUnaPosicion() {

        // Se determina si debe ir a la estación o al destino final.
        Location destino = obtenerDestinoActual();

        // Se calcula la siguiente ubicación de la ruta.
        Location siguiente = location.siguienteUbicacion(destino);

        // Se consume batería antes de actualizar la ubicación.
        reduceBatteryLevel();

        // Se actualiza la posición de la bicicleta.
        location = siguiente;
    }

    /**
     * Comprueba si la bicicleta ha llegado al destino final o a la
     * estación de recarga después de moverse.
     *
     * @param step Turno actual de la simulación.
     * @return true si ha llegado a alguno de esos destinos.
     */
    private boolean comprobarLlegada(int step) {

        // Se comprueba primero si ha llegado al destino final.
        boolean resultado = location.equals(targetLocation);

        if (resultado) {

            // Se registra el turno en el que ha llegado.
            arrivingStep = step;

        } else if (rechargingLocation != null
                && location.equals(rechargingLocation)) {

            // Se indica que ha llegado a la estación de recarga.
            resultado = true;
        }

        return resultado;
    }

    /**
     * Ejecuta la acción de la bicicleta durante un turno.
     * Si está parada, incrementa idleCount.
     * Si puede moverse, avanza y consume batería.
     *
     * @param step Número del turno actual.
     */
    /**
     * Comprueba que la batería permite completar el trayecto inmediato.
     * Evita consumir parcialmente la batería cuando no se puede alcanzar
     * ni la estación asignada ni el destino final.
     *
     * @return true si hay energía suficiente para llegar al destino inmediato.
     */
    protected final boolean puedeAlcanzarDestinoActual() {
        int pasos = location.distancia(obtenerDestinoActual());
        int energiaNecesaria = pasos * MOVING_COST;
        return batteryLevel >= energiaNecesaria;
    }

    public void act(int step) {

        // Si está en un destino, permanece parada durante este turno.
        if (debeEsperar()) {

            // Se incrementa el número de turnos de espera.
            idleCount++;

        } else if (!puedeAlcanzarDestinoActual()) {

            // Si no dispone de energía para completar el trayecto inmediato,
            // permanece en su posición en lugar de avanzar y quedarse varada.
            idleCount++;

        } else {

            // Se desplaza una posición hacia su destino.
            avanzarUnaPosicion();

            // Se comprueba si ha llegado al destino o a la estación.
            boolean haLlegado = comprobarLlegada(step);

            // Si ha llegado a la estación de recarga, intenta recargar.
            if (haLlegado && rechargingLocation != null
                    && location.equals(rechargingLocation)
                    && !location.equals(targetLocation)) {

                recharge();
            }
        }
    }

    /**
     * Comprueba si dos bicicletas son iguales.
     * Dos bicicletas se consideran iguales si tienen el mismo identificador.
     *
     * @param otro Objeto con el que se compara esta bicicleta.
     * @return true si tienen el mismo identificador; false en caso contrario.
     */
    @Override
    public boolean equals(Object otro) {

        // Se comprueba primero si ambas referencias son idénticas.
        boolean resultado;

        if (this == otro) {
            resultado = true;

        } else if (otro == null) {
            resultado = false;

        } else if (!(otro instanceof ElectricBike)) {
            resultado = false;

        } else {

            // Se convierte el objeto para comparar su identificador.
            ElectricBike otra = (ElectricBike) otro;

            // La igualdad depende del identificador de la bicicleta.
            resultado = idBike.equals(otra.idBike);
        }

        return resultado;
    }

    /**
     * Calcula el código hash de la bicicleta a partir de su identificador.
     *
     * @return Código hash de la bicicleta.
     */
    @Override
    public int hashCode() {

        // Se utiliza el mismo atributo que determina la igualdad.
        int resultado = idBike.hashCode();

        return resultado;
    }

    /**
     * Devuelve una representación textual de la bicicleta.
     *
     * @return Cadena con sus datos principales y su ruta.
     */
    @Override
    public String toString() {

        // Se construye la representación con los datos de la bicicleta.
        String resultado = "(ElectricBike: " + idBike + ", "
            + batteryCapacity + "wh, "
            + batteryLevel + "wh, "
            + chargesCount + ", "
            + chargestCost + "€, "
            + idleCount + ", "
            + getStringRoute() + ")";

        return resultado;
    }
}
