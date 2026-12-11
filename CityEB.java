
/**
 * Representa una bicicleta eléctrica de tipo City.
 * Hereda el comportamiento de PriorityEB y también
 * puede cargar en docks UltraFastDock.
 */
public class CityEB extends PriorityEB
{
    /**
     * Constructor de CityEB.
     *
     * @param company empresa a la que pertenece la bicicleta
     * @param location localización inicial
     * @param targetLocation localización de destino
     * @param id identificador de la bicicleta
     * @param batteryCapacity capacidad de la batería
     */
    public CityEB(EBCompany company, Location location,
                  Location targetLocation, String id,
                  int batteryCapacity)
    {
        super(company, location, targetLocation, id, batteryCapacity);
    }

    /**
     * Selecciona el dock al que puede desplazarse para recargar,
     * incluyendo PriorityDock y UltraFastDock.
     */
    @Override
    public void calculateRechargingPosition()
    {
        // Aquí implementaremos la selección del dock.
    }
}
