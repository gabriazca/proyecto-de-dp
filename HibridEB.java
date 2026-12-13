
/**
 * Representa una bicicleta eléctrica de tipo Hibrid.
 */
public class HibridEB extends PriorityEB
{
    /**
     * Constructor de HibridEB.
     *
     * @param company empresa a la que pertenece la bicicleta
     * @param location localización inicial
     * @param targetLocation localización de destino
     * @param id identificador de la bicicleta
     * @param batteryCapacity capacidad de la batería
     */
    public HibridEB(EBCompany company, Location location,
                    Location targetLocation, String id,
                    int batteryCapacity)
    {
        super(company, location, targetLocation, id, batteryCapacity);
    }
}
