
/**
 * Modela un dock de carga ultrarrápida que permite cargar
 * exclusivamente bicicletas eléctricas de tipo PremiumEB.
 * Aplica un recargo del 10% sobre el coste de la recarga.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026.12.08
 */
public class UltraFastDock extends Dock {

    /**
     * Construye un dock ultrarrápido con sus características.
     *
     * @param id Identificador del dock.
     * @param speed Velocidad de carga del dock.
     * @param fee Tarifa de carga del dock.
     * @param company Compañía a la que pertenece el dock.
     */
    public UltraFastDock(String id, int speed, float fee,
                         EBCompany company) {

        // Se delega la inicialización de los atributos en la clase padre.
        super(id, speed, fee, company);
    }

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

    /**
     * Comprueba si una bicicleta eléctrica es compatible
     * con este dock.
     *
     * @param eb Bicicleta eléctrica que se quiere cargar.
     * @return true si es PremiumEB y false en caso contrario.
     * @throws NullPointerException Si la bicicleta es null.
     */
    @Override
    protected boolean isCompatible(ElectricBike eb) {

        // Se comprueba que la bicicleta recibida sea válida.
        validarBicicleta(eb);

        // Los docks ultrarrápidos solo admiten bicicletas PremiumEB.
        boolean resultado = eb instanceof PremiumEB;

        return resultado;
    }

    /**
     * Calcula el precio de la recarga aplicando un recargo del 10%.
     *
     * @param wh Cantidad de energía que se va a cargar.
     * @return Precio total de la recarga con el recargo aplicado.
     */
    @Override
    protected float calculateChargingCost(int wh) {

        // Primero se calcula la tarifa con el recargo del diez por ciento.
        float tarifaConRecargo = getChargingFee() * 1.1f;

        // Se multiplica la tarifa resultante por la energía cargada.
        float coste = wh * tarifaConRecargo;

        // Se devuelve el coste final.
        float resultado = coste;

        return resultado;
    }
}
