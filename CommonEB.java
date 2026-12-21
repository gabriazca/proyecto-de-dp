
/**
 * Representa una bicicleta eléctrica de tipo Common.
 * Solo puede recargar en docks StandardDock.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026
 */
public class CommonEB extends ElectricBike {

    /**
     * Constructor de CommonEB.
     *
     * @param company empresa a la que pertenece la bicicleta
     * @param location localización inicial
     * @param targetLocation localización de destino
     * @param id identificador de la bicicleta
     * @param batteryCapacity capacidad de la batería
     */
    public CommonEB(EBCompany company, Location location,
                    Location targetLocation, String id,
                    int batteryCapacity) {

        // Se inicializan los atributos heredados de ElectricBike.
        super(company, location, targetLocation, id, batteryCapacity);
    }

    /**
     * Realiza la recarga de la bicicleta.
     */
    @Override
    public void recharge() {

        // Se obtiene la estación donde debe realizarse la recarga.
        BikeStation station = getCompany().getBikeStation(getRechargingLocation());

        // Se busca un StandardDock libre en la estación.
        Dock dockLibre = buscarStandardDockLibre(station);

        // Solo se realiza la recarga si existe un dock disponible.
        if (dockLibre != null) {
            realizarRecarga(dockLibre);
        }
    }

    /**
     * Busca un StandardDock libre en una estación.
     *
     * @param station estación donde se buscará el dock
     * @return primer StandardDock libre encontrado o null si no existe
     */
    private Dock buscarStandardDockLibre(BikeStation station) {

        Dock resultado = null;

        // La estación centraliza la selección según compatibilidad y orden.
        if (station != null) {
            resultado = station.getFirstCompatibleDock(this);
        }

        return resultado;
    }

    /**
     * Ejecuta el proceso completo de recarga en el dock seleccionado.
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
