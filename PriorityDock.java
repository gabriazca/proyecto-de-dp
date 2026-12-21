
/**
 * Modela un dock prioritario que permite cargar únicamente
 * bicicletas eléctricas de tipo PriorityEB.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026.12.08
 */
public class PriorityDock extends Dock {

    // ==================================================
    // CONSTRUCTOR
    // ==================================================

    /**
     * Construye un dock prioritario con sus características.
     *
     * @param id Identificador del dock.
     * @param speed Velocidad de carga del dock.
     * @param fee Tarifa de carga del dock.
     * @param company Compañía a la que pertenece el dock.
     */
    public PriorityDock(String id, int speed, float fee,
                        EBCompany company) {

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
     * @return true si es PriorityEB y false en caso contrario.
     * @throws NullPointerException Si la bicicleta es null.
     */
    @Override
    protected boolean isCompatible(ElectricBike eb) {

        // Se comprueba que la bicicleta recibida sea válida.
        validarBicicleta(eb);

        // Solo se permiten bicicletas de tipo PriorityEB.
        boolean resultado = eb instanceof PriorityEB;

        return resultado;
    }

    // ==================================================
    // CÁLCULO DEL COSTE
    // ==================================================

    /**
     * Calcula el precio de la recarga con la tarifa normal.
     *
     * @param wh Cantidad de energía que se va a cargar.
     * @return Precio total de la recarga.
     */
    @Override
    protected float calculateChargingCost(int wh) {

        // Se multiplica la energía cargada por la tarifa del dock.
        float coste = wh * getChargingFee();

        // Se devuelve el coste calculado.
        float resultado = coste;

        return resultado;
    }
}
