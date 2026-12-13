/**
 * Modela un dock solar que permite cargar bicicletas
 * eléctricas de tipo UrbanEB y aplica un descuento
 * del 10% en el coste de la recarga.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026.12.08
 */
public class SolarDock extends Dock
{
    /**
     * Constructor de los objetos de la clase SolarDock.
     *
     * @param id identificador del dock.
     * @param speed velocidad de carga del dock.
     * @param fee tarifa de carga del dock.
     * @param company compañía a la que pertenece el dock.
     */
    public SolarDock(String id, int speed, float fee, EBCompany company)
    {
        super(id, speed, fee, company);
    }

    /**
     * Comprueba si una bicicleta eléctrica es compatible
     * con este dock.
     *
     * @param eb bicicleta eléctrica que se quiere cargar.
     * @return true si es UrbanEB y false en caso contrario.
     * @throws NullPointerException si la bicicleta es null.
     */
    @Override
    protected boolean isCompatible(ElectricBike eb)
    {
        if (eb == null) {
            throw new NullPointerException(
                "La bicicleta no puede ser null");
        }

        return eb instanceof UrbanEB;
    }

    /**
     * Calcula el precio de la recarga aplicando
     * un descuento del 10%.
     *
     * @param wh cantidad de energía que se va a cargar.
     * @return precio total de la recarga con descuento.
     */
    @Override
    protected float calculateChargingCost(int wh)
    {
        float coste = wh * getChargingFee();

        float descuento = coste * 0.1f;

        coste = coste - descuento;

        return coste;
    }
}