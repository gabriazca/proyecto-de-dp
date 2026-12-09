/**
 * Representa un dock que permite cargar cualquier tipo
 * de bicicleta eléctrica y aplica el recargo de UltraFastDock.
 */
public class SuperDock extends UltraFastDock
{
    /**
     * Constructor de SuperDock.
     * 
     * @param id identificador del dock
     * @param speed velocidad de carga
     * @param fee tarifa de carga
     */
    public SuperDock(String id, int speed, float fee)
    {
        super(id, speed, fee);
    }

    /**
     * Comprueba si la bicicleta es compatible con este dock.
     * 
     * @param eb bicicleta que se quiere cargar
     * @return true si la bicicleta no es null
     */
    @Override
    protected boolean isCompatible(ElectricBike eb)
    {
        if (eb == null) {
            throw new NullPointerException("La bicicleta no puede ser null");
        }

        return true;
    }
}