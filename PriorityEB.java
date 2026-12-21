
/**
 * Representa una bicicleta eléctrica de tipo Priority.
 * Puede desplazarse hasta dos localizaciones por turno
 * y solo puede recargar en docks PriorityDock.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026
 */
public class PriorityEB extends ElectricBike {

    /**
     * Constructor de PriorityEB.
     *
     * @param company empresa a la que pertenece la bicicleta
     * @param location localización inicial de la bicicleta
     * @param targetLocation localización de destino
     * @param id identificador de la bicicleta
     * @param batteryCapacity capacidad de la batería
     */
    public PriorityEB(EBCompany company, Location location,
                      Location targetLocation, String id,
                      int batteryCapacity) {

        // Se inicializan los atributos heredados.
        super(company, location, targetLocation, id, batteryCapacity);
    }

    /**
     * Realiza la recarga utilizando únicamente PriorityDock.
     */
    @Override
    public void recharge() {

        // Se obtiene la estación correspondiente a la ubicación de recarga.
        BikeStation station = getCompany().getBikeStation(getRechargingLocation());

        // Se busca un PriorityDock libre.
        Dock dockLibre = buscarPriorityDockLibre(station);

        // Solo se recarga cuando existe un dock disponible.
        if (dockLibre != null) {
            realizarRecarga(dockLibre);
        }
    }

    /**
     * Busca un PriorityDock libre en una estación.
     *
     * @param station estación donde se buscará el dock
     * @return dock libre encontrado o null si no existe
     */
    private Dock buscarPriorityDockLibre(BikeStation station) {

        // Inicialmente no se dispone de ningún dock.
        Dock resultado = null;

        // La estación selecciona el dock compatible más rápido que esté libre.
        if (station != null) {
            resultado = station.getFastestCompatibleDock(this);
        }

        return resultado;
    }

    /**
     * Realiza las operaciones necesarias para recargar la bicicleta.
     *
     * @param dock dock donde se realizará la recarga
     */
    private void realizarRecarga(Dock dock) {

        // Se calcula la energía necesaria para completar la batería.
        int whCargados = getBatteryCapacity() - getBatteryLevel();

        // Se registra el dock utilizado y el orden de la recarga.
        registrarDockUtilizado(dock);

        // Se registra la energía cargada y se incrementa el contador.
        float coste = dock.recharge(this, whCargados);

        // La clase base centraliza la actualización de las métricas.
        actualizarDatosRecarga(whCargados, coste);

        // Se libera el dock para futuros usos.
        dock.release();

        // Se recalcula la ruta con la batería completa.
        calculateRoute();
    }

    /**
     * Gestiona el desplazamiento de hasta dos localizaciones
     * por turno.
     *
     * @param step turno actual de la simulación
     */
    @Override
    public void act(int step) {

        // Si ya ha llegado al destino o está esperando en la estación,
        // no realiza ningún movimiento durante este turno.
        if (debePermanecerParada()) {
            incrementarIdleCount();

        } else if (!puedeAlcanzarDestinoActual()) {
            // No consume batería si no puede completar el trayecto asignado.
            incrementarIdleCount();

        } else {

            // Se determina si debe dirigirse a la estación o al destino.
            Location destino = obtenerDestinoMovimiento();

            // Se intenta realizar el primer movimiento.
            boolean haLlegado = realizarMovimiento(destino, step);

            // Si no ha llegado a ningún destino y tiene batería,
            // puede realizar el segundo movimiento.
            if (!haLlegado && puedeRealizarMovimiento()) {
                realizarMovimiento(destino, step);
            }
        }
    }

    /**
     * Comprueba si la bicicleta debe permanecer parada.
     *
     * @return true si ha llegado al destino o está en su estación
     */
    private boolean debePermanecerParada() {

        // Se comprueba si ya se encuentra en un destino o estación asignada.
        boolean resultado = getLocation().equals(getTargetLocation())
                || (getRechargingLocation() != null
                && getLocation().equals(getRechargingLocation()));

        return resultado;
    }

    /**
     * Obtiene el destino al que debe dirigirse la bicicleta.
     *
     * @return estación de recarga si existe, o destino final
     */
    private Location obtenerDestinoMovimiento() {

        Location resultado;

        // Se prioriza la estación de recarga cuando está asignada.
        if (getRechargingLocation() != null) {
            resultado = getRechargingLocation();
        } else {
            resultado = getTargetLocation();
        }

        return resultado;
    }

    /**
     * Comprueba si la batería permite realizar un movimiento.
     *
     * @return true si dispone de al menos la energía de un movimiento
     */
    private boolean puedeRealizarMovimiento() {

        // Se requiere al menos la energía de un desplazamiento.
        boolean resultado = getBatteryLevel() >= MOVING_COST;

        return resultado;
    }

    /**
     * Realiza un movimiento hacia el destino indicado.
     *
     * @param destino destino del movimiento
     * @param step turno actual de la simulación
     * @return true si ha llegado al destino final o a la estación
     */
    private boolean realizarMovimiento(Location destino, int step) {

        boolean haLlegado = false;

        // Se calcula la siguiente ubicación y se consume batería.
        Location siguiente = getLocation().siguienteUbicacion(destino);
        reduceBatteryLevel();
        setLocation(siguiente);

        // Se comprueba si ha llegado al destino final.
        if (getLocation().equals(getTargetLocation())) {
            registrarLlegada(step);
            haLlegado = true;

        // Si llega a la estación, intenta realizar la recarga.
        } else if (getRechargingLocation() != null
                && getLocation().equals(getRechargingLocation())) {
            recharge();
            haLlegado = true;
        }

        return haLlegado;
    }
}
