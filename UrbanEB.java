
/**
 * Representa una bicicleta eléctrica de tipo Urban.
 * Puede recargar en docks StandardDock y SolarDock.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026
 */
public class UrbanEB extends ElectricBike {

    /**
     * Constructor de UrbanEB.
     *
     * @param company empresa a la que pertenece la bicicleta
     * @param location ubicación inicial de la bicicleta
     * @param targetLocation destino de la bicicleta
     * @param id identificador de la bicicleta
     * @param batteryCapacity capacidad máxima de la batería
     */
    public UrbanEB(EBCompany company, Location location,
                   Location targetLocation, String id,
                   int batteryCapacity) {

        // Se inicializan los atributos heredados.
        super(company, location, targetLocation, id, batteryCapacity);
    }

    /**
     * Realiza la recarga de la bicicleta.
     */
    @Override
    public void recharge() {

        // Se obtiene la estación correspondiente a la ubicación de recarga.
        BikeStation station = getCompany().getBikeStation(getRechargingLocation());

        // Se busca un dock compatible que esté libre.
        Dock dockLibre = buscarDockLibre(station);

        // Solo se realiza la recarga cuando existe un dock disponible.
        if (dockLibre != null) {
            realizarRecarga(dockLibre);
        }
    }

    /**
     * Busca un dock StandardDock o SolarDock libre en una estación.
     *
     * @param station estación donde se buscará el dock
     * @return dock compatible libre o null si no se encuentra ninguno
     */
    private Dock buscarDockLibre(BikeStation station) {

        Dock resultado = null;

        // La estación selecciona el dock compatible con menor coste efectivo.
        if (station != null) {
            resultado = station.getCheapestCompatibleDock(this);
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

        // Se libera el dock para que pueda utilizarlo otra bicicleta.
        dock.release();

        // Se recalcula la ruta con la batería completa.
        calculateRoute();
    }
}
