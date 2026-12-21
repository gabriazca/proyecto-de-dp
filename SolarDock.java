
/**
 * Modela un dock solar que permite cargar bicicletas
 * eléctricas de tipo UrbanEB y aplica un descuento
 * del 10% en el coste de la recarga.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026.12.08
 */
public class SolarDock extends Dock {

    // ==================================================
    // CONSTRUCTOR
    // ==================================================

    /**
     * Construye un dock solar con sus características.
     *
     * @param id Identificador del dock.
     * @param speed Velocidad de carga del dock.
     * @param fee Tarifa de carga del dock.
     * @param company Compañía a la que pertenece el dock.
     */
    public SolarDock(String id, int speed, float fee, EBCompany company) {

        // Se delega la inicialización de los atributos en la clase padre.
        super(id, speed, fee, company);
    }

    // ==================================================
    // VALIDACIONES
    // ==================================================

    /**
     * Comprueba que la bicicleta recibida no sea null.
     *
     * @param eb Bicicleta que se desea comprobar.
     * @throws NullPointerException Si la bicicleta es null.
     */
    private void validarBicicleta(ElectricBike eb) {

        // No se puede comprobar la compatibilidad de una bicicleta inexistente.
        if (eb == null) {
            throw new NullPointerException(
                "La bicicleta no puede ser null");
        }
    }

    // ==================================================
    // COMPATIBILIDAD
    // ==================================================

    /**
     * Comprueba si una bicicleta eléctrica es compatible
     * con este dock.
     *
     * @param eb Bicicleta eléctrica que se quiere cargar.
     * @return true si es UrbanEB y false en caso contrario.
     * @throws NullPointerException Si la bicicleta es null.
     */
    @Override
    protected boolean isCompatible(ElectricBike eb) {

        // Se comprueba que la bicicleta recibida sea válida.
        validarBicicleta(eb);

        // Los docks solares únicamente admiten bicicletas UrbanEB.
        boolean resultado = eb instanceof UrbanEB;

        return resultado;
    }

    // ==================================================
    // CÁLCULO DEL COSTE
    // ==================================================

    /**
     * Calcula el precio de la recarga aplicando un descuento del 10%.
     *
     * @param wh Cantidad de energía que se va a cargar.
     * @return Precio total de la recarga con descuento.
     */
    @Override
    protected float calculateChargingCost(int wh) {

        // Se calcula el coste inicial utilizando la tarifa del dock.
        float coste = wh * getChargingFee();

        // Se calcula el descuento correspondiente al 10%.
        float descuento = coste * 0.1f;

        // Se resta el descuento al coste inicial.
        coste = coste - descuento;

        // Se devuelve el coste final de la recarga.
        float resultado = coste;

        return resultado;
    }
}
