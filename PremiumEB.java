
/**
 * Representa una bicicleta eléctrica de tipo Premium.
 * Solo puede recargar en docks UltraFastDock.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026.10.13
 */
public class PremiumEB extends ElectricBike {

    /**
     * Construye una bicicleta eléctrica de tipo Premium.
     *
     * @param company compañía a la que pertenece la bicicleta
     * @param location ubicación inicial de la bicicleta
     * @param targetLocation destino de la bicicleta
     * @param id identificador de la bicicleta
     * @param batteryCapacity capacidad máxima de la batería
     */
    public PremiumEB(EBCompany company, Location location,
                     Location targetLocation, String id,
                     int batteryCapacity) {

        // Se delega la inicialización de los atributos en la clase padre.
        super(company, location, targetLocation, id, batteryCapacity);
    }

    /**
     * Busca un UltraFastDock libre en la estación de recarga actual.
     *
     * @return primer UltraFastDock libre encontrado o null si no existe
     */
    private Dock buscarUltraFastDockLibre() {

        // Se obtiene la estación correspondiente a la ubicación de recarga.
        BikeStation station = getCompany().getBikeStation(getRechargingLocation());
        Dock resultado = null;

        // La estación devuelve el dock compatible de mayor velocidad.
        if (station != null) {
            resultado = station.getFastestCompatibleDock(this);
        }

        return resultado;
    }

    /**
     * Realiza la recarga de la bicicleta Premium.
     */
    @Override
    public void recharge() {

        // Se busca un UltraFastDock disponible en la estación.
        Dock dockLibre = buscarUltraFastDockLibre();

        // Solo se continúa si se ha encontrado un dock compatible y libre.
        if (dockLibre != null) {

            // Se calcula la energía que necesita la bicicleta.
            int whCargados = getBatteryCapacity() - getBatteryLevel();

            // Se registra el dock utilizado y el orden de la recarga.
            registrarDockUtilizado(dockLibre);

            // El dock realiza la recarga y devuelve el coste.
            float coste = dockLibre.recharge(this, whCargados);

            // Se actualizan las métricas de la bicicleta.
            actualizarDatosRecarga(whCargados, coste);

            // Se libera el dock para que pueda utilizarlo otra bicicleta.
            dockLibre.release();

            // Se vuelve a calcular la ruta con la batería completa.
            calculateRoute();
        }
    }
}
