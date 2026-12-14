import java.util.LinkedHashSet;
import java.util.Set;
import java.util.Iterator;

/**
 * Modela los elementos comunes de una bicicleta eléctrica (EB) que funciona
 * dentro de la simulación, desplazándose hacia un destino y pudiendo recargarse.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @author DP classes
 * @version 2026.10.13
 */
public class ElectricBike
{
    // ==================================================
    // CONSTANTE
    // ==================================================

    /**
     * Energía consumida por la bicicleta en cada paso de movimiento (Wh).
     */
    protected static final int MOVING_COST = 5;

    // ==================================================
    // ATRIBUTOS
    // ==================================================

    /**
     * Identificador único de la bicicleta eléctrica, compuesto por 6 caracteres.
     */
    protected String idBike;

    /**
     * Empresa a la que está suscrita la bicicleta eléctrica.
     */
    protected EBCompany company;

    /**
     * Ubicación actual de la bicicleta en la ciudad.
     */
    protected Location location;

    /**
     * Ubicación de destino a la que debe desplazarse la bicicleta.
     */
    protected Location targetLocation;

    /**
     * Ubicación de la estación intermedia a la que debe ir la bicicleta
     * para recargarse. Puede ser null si no necesita recargar.
     */
    protected Location rechargingLocation;

    /**
     * Número de turnos que la bicicleta lleva parada sin desplazarse.
     */
    protected int idleCount;

    /**
     * Capacidad máxima de la batería de la bicicleta, expresada en Wh.
     */
    protected int batteryCapacity;

    /**
     * Nivel actual de energía de la batería, expresado en Wh.
     */
    protected int batteryLevel;

    /**
     * Cantidad total de Wh que se han cargado en la bicicleta.
     */
    protected int wsCharged;

    /**
     * Número total de recargas que ha realizado la bicicleta.
     */
    protected int chargesCount;

    /**
     * Coste total de las recargas realizadas por la bicicleta, expresado en euros.
     */
    protected float chargestCost;

    /**
     * Colección de docks en los que la bicicleta ha realizado alguna recarga.
     * Mantiene el orden en el que se han añadido.
     */
    protected Set<Dock> docks;

    /**
     * Número del turno en el que la bicicleta llega a su destino final.
     * Tiene el valor -1 si todavía no ha llegado.
     */
    protected int arrivingStep;

    // ==================================================
    // CONSTRUCTOR
    // ==================================================

    /**
     * Constructor de la clase ElectricBike.
     *
     * @param company Empresa que gestiona la bicicleta eléctrica. No puede ser null.
     * @param location Ubicación inicial de la bicicleta. No puede ser null.
     * @param targetLocation Destino final de la bicicleta. No puede ser null.
     * @param id Identificador de la bicicleta. No puede ser null.
     * @param batteryCapacity Capacidad máxima de la batería. Debe ser no negativa.
     * @throws NullPointerException Si company, location, targetLocation o id son null.
     * @throws IllegalArgumentException Si la capacidad de la batería es negativa.
     */
    public ElectricBike(EBCompany company, Location location,
                        Location targetLocation, String id, int batteryCapacity)
    {
        // Se comprueba que los parámetros obligatorios no sean nulos.
        if (id == null || company == null || location == null || targetLocation == null) {
            throw new NullPointerException("Ningún valor puede ser null");
        }

        // Se comprueba que la capacidad de la batería sea válida.
        if (batteryCapacity < 0) {
            throw new IllegalArgumentException(
                "La capacidad de la batería no puede ser negativa");
        }

        idBike = id;
        this.company = company;
        this.location = location;
        this.targetLocation = targetLocation;

        // Se inicializan los contadores y valores de la batería.
        idleCount = 0;
        this.batteryCapacity = batteryCapacity;
        batteryLevel = batteryCapacity;
        wsCharged = 0;
        chargesCount = 0;
        chargestCost = 0;
        arrivingStep = -1;

        // Se crea la colección de docks y se deja sin estación de recarga asignada.
        docks = new LinkedHashSet<>();
        rechargingLocation = null;
    }

    // ==================================================
    // GETTERS Y SETTERS
    // ==================================================

    /**
     * Obtiene el identificador de la bicicleta eléctrica.
     *
     * @return El identificador de la bicicleta.
     */
    public String getIdBike()
    {
        return idBike;
    }

    /**
     * Obtiene el turno en el que la bicicleta ha llegado a su destino.
     *
     * @return Número del turno de llegada, o -1 si todavía no ha llegado.
     */
    public int getArrivingStep()
    {
        return arrivingStep;
    }

    /**
     * Obtiene el número total de recargas realizadas por la bicicleta.
     *
     * @return Número de recargas realizadas.
     */
    public int getChargesCount()
    {
        return chargesCount;
    }

    /**
     * Obtiene la cantidad total de energía cargada en la bicicleta.
     *
     * @return Cantidad total de energía cargada, expresada en Wh.
     */
    public int getWsCharged()
    {
        return wsCharged;
    }

    /**
     * Obtiene el coste total acumulado de las recargas.
     *
     * @return Coste total de las recargas, expresado en euros.
     */
    public float getChargestCost()
    {
        return chargestCost;
    }

    /**
     * Obtiene el conjunto de docks en los que la bicicleta ha recargado.
     * Mantiene el orden en el que se han utilizado.
     *
     * @return Conjunto de docks utilizados por la bicicleta.
     */
    public Set<Dock> getDocks()
    {
        return docks;
    }

    /**
     * Obtiene la ubicación del destino final.
     *
     * @return El destino final de la bicicleta.
     */
    public Location getTargetLocation()
    {
        return targetLocation;
    }

    /**
     * Obtiene la ubicación temporal de recarga.
     *
     * @return La ubicación de la próxima BikeStation que debe visitar,
     * o null si no hay ninguna recarga planificada.
     */
    public Location getRechargingLocation()
    {
        return rechargingLocation;
    }

    /**
     * Obtiene una representación en texto de la ruta planificada,
     * incluyendo la parada de recarga si existe.
     *
     * @return Una cadena que muestra la ruta.
     */
    public String getStringRoute()
    {
        String resultado;

        // Se comienza indicando la ubicación actual.
        resultado = location + " , ";

        // Si existe una estación de recarga, se incluye en la ruta.
        if (rechargingLocation != null) {
            resultado = resultado + rechargingLocation + " , ";
        }

        // Se añade el destino final.
        resultado = resultado + targetLocation;

        return resultado;
    }

    /**
     * Establece la ubicación temporal de recarga de la bicicleta.
     *
     * @param location Ubicación de la estación donde debe recargarse.
     * Puede ser null si no hay ninguna recarga planificada.
     * @throws NullPointerException Si location es null.
     */
    public void setRechargingLocation(Location location)
    {
        // Se evita asignar una ubicación nula.
        if (location == null) {
            throw new NullPointerException("El valor no puede ser null");
        }
        rechargingLocation = location;
    }

    /**
     * Establece la ubicación actual de la bicicleta.
     *
     * @param location Ubicación en la que se encuentra. No puede ser null.
     * @throws NullPointerException Si location es null.
     */
    public void setLocation(Location location)
    {
        // Se evita asignar una ubicación nula.
        if (location == null) {
            throw new NullPointerException("El valor no puede ser null");
        }

        this.location = location;
    }

    /**
     * Establece la ubicación del destino final.
     *
     * @param location Lugar al que debe dirigirse. No puede ser null.
     * @throws NullPointerException Si location es null.
     */
    public void setTargetLocation(Location location)
    {
        // Se comprueba que el nuevo destino sea válido.
        if (location == null) {
            throw new NullPointerException("El valor no puede ser null");
        }

        targetLocation = location;
    }

    // ==================================================
    // MÉTODOS
    // ==================================================

    /**
     * Obtiene la distancia desde la ubicación actual hasta la posición
     * a la que debe desplazarse la bicicleta.
     *
     * @return La distancia hasta la siguiente posición de destino.
     */
    public int distanceToTheTargetLocation()
    {
        int pasos;

        // Se comprueba si la bicicleta tiene que dirigirse a una estación.
        if (rechargingLocation != null) {
            pasos = location.distancia(rechargingLocation);
        } else {
            // Si no necesita recargar, se dirige al destino final.
            pasos = location.distancia(targetLocation);
        }

        return pasos;
    }

    /**
     * Comprueba si el nivel actual de batería es suficiente
     * para llegar al destino final.
     *
     * @return true si tiene batería suficiente, false en caso contrario.
     */
    public boolean enoughBattery()
    {
        boolean combustible = true;

        // Se calcula la energía necesaria para llegar al destino final.
        int pasos = location.distancia(targetLocation);
        int energiaNecesaria = pasos * MOVING_COST;

        if (energiaNecesaria > batteryLevel) {
            combustible = false;
        }

        return combustible;
    }

    /**
     * Incrementa el número de recargas realizadas por esta bicicleta.
     */
    public void incrementCharges()
    {
        chargesCount++;
    }

    /**
     * Añade el coste de una recarga al coste total acumulado.
     *
     * @param docks Dock utilizado para realizar la recarga.
     */
    public void incrementChargesCost(Dock docks)
    {
        // Se calcula la energía que necesita la bicicleta para llenarse.
        int wh = batteryCapacity - batteryLevel;

        // Se multiplica la energía cargada por la tarifa del dock.
        chargestCost = chargestCost + (wh * docks.getChargingFee());
    }

    /**
     * Reduce el nivel de batería según el coste energético
     * de un paso de movimiento (5 Wh).
     * Se asegura de que el nivel de batería no sea inferior a cero.
     */
    public void reduceBatteryLevel()
    {
        if (batteryLevel > 0) {
            batteryLevel = batteryLevel - MOVING_COST;

            // Se evita que la batería tenga un valor negativo.
            if (batteryLevel < 0) {
                batteryLevel = 0;
            }
        } else {
            batteryLevel = 0;
        }
    }

    /**
     * Determina la mejor BikeStation intermedia que debe visitar
     * la bicicleta para recargarse si no puede llegar a su destino.
     * Establece rechargingLocation con la ubicación de la estación elegida.
     */
    public void calculateRechargingPosition()
    {
        int menorDistancia = Integer.MAX_VALUE;
        Location estacionActual = null;

        rechargingLocation = null;

        if (!enoughBattery()) {

            Iterator<BikeStation> it = company.getStations().iterator();

            while (it.hasNext()) {
                BikeStation station = it.next();

                int distanciaActual =
                    location.distancia(station.getLocation());

                int energiaNecesaria = distanciaActual * MOVING_COST;

                // Se guarda la estación en la que está la bicicleta.
                if (location.equals(station.getLocation())) {
                    estacionActual = station.getLocation();
                }

                // No se elige la estación actual como primera parada.
                if (!location.equals(station.getLocation()) &&
                    batteryLevel >= energiaNecesaria) {

                    int distanciaLlegada =
                        station.getLocation().distancia(targetLocation);

                    int distanciaTotal =
                        distanciaActual + distanciaLlegada;

                    if (distanciaTotal < menorDistancia) {
                        menorDistancia = distanciaTotal;
                        rechargingLocation = station.getLocation();
                    }
                }
            }

            // Si no puede llegar a otra estación, permanece en la actual.
            if (rechargingLocation == null && estacionActual != null) {
                rechargingLocation = estacionActual;
            }
        }
    }

    /**
     * Calcula la ruta óptima para la bicicleta.
     * Si tiene batería suficiente para llegar a su destino, irá directamente.
     * Si no tiene suficiente batería, buscará una estación intermedia para recargar.
     */
    public void calculateRoute()
    {
        // Si tiene batería suficiente, se elimina la parada de recarga.
        if (enoughBattery()) {
            rechargingLocation = null;
        } else {
            calculateRechargingPosition();
        }
    }

    /**
     * Simula el proceso de recarga cuando la bicicleta llega
     * a una rechargingLocation.
     * La batería se carga completamente, se calcula el coste
     * y se vuelve a calcular la ruta.
     */
    public void recharge()
    {
        // Se obtiene la estación que corresponde a la ubicación de recarga.
        BikeStation station = company.getBikeStation(rechargingLocation);

        // Se busca un dock libre en la estación.
        Dock dockLibre = null;

        if (station != null) {
            for (Dock dock : station.getDocks()) {
                if (dock.isFree()) {
                    dockLibre = dock;
                    break;
                }
            }
        }

        // Si se encuentra un dock libre, se realiza la recarga.
        if (dockLibre != null) {
            int whCargados = batteryCapacity - batteryLevel;

            // Se actualizan los datos de la bicicleta.
            docks.add(dockLibre);
            wsCharged = wsCharged + whCargados;
            incrementCharges();

            // Se realiza la recarga desde el propio dock.
            float coste = dockLibre.recharge(this, whCargados);

            // Se actualiza el coste de la bicicleta.
            chargestCost = chargestCost + coste;

            // Se completa la batería.
            batteryLevel = batteryCapacity;

            // Se libera el dock al terminar la recarga.
            dockLibre.release();

            // Se calcula de nuevo la ruta con la batería completa.
            calculateRoute();
        }
    }

    /**
     * Realiza una acción de la bicicleta durante un turno de la simulación.
     * La bicicleta se mueve hacia su destino o hacia la estación de recarga.
     * Si ya ha llegado a su destino, incrementa el contador idleCount.
     *
     * @param step Número del turno actual de la simulación.
     */
    public void act(int step)
    {
        // Si ya ha llegado a su destino final, permanece parada.
        if (location.equals(targetLocation)) {
            idleCount++;
        }
        // Si ya está en la estación de recarga asignada, espera allí.
        else if (rechargingLocation != null &&
                 location.equals(rechargingLocation)) {
            idleCount++;
        }
        else {
            Location destino;

            // Se decide si debe dirigirse a la estación o al destino final.
            if (rechargingLocation != null) {
                destino = rechargingLocation;
            } else {
                destino = targetLocation;
            }

            // Se calcula la siguiente posición y se consume batería.
            Location siguiente = location.siguienteUbicacion(destino);
            reduceBatteryLevel();
            location = siguiente;

            // Si llega al destino final, se guarda el turno de llegada.
            if (location.equals(targetLocation)) {
                arrivingStep = step;
            }
            // Si llega a la estación, intenta recargar.
            else if (rechargingLocation != null &&
                     location.equals(rechargingLocation)) {        
                recharge();
            }
            else {
                reduceBatteryLevel();
            }
        }
    }

    // ==================================================
    // EQUALS Y HASHCODE
    // ==================================================

    /**
     * Comprueba si dos bicicletas eléctricas son iguales.
     * Dos bicicletas son iguales si tienen el mismo identificador.
     *
     * @param otro Objeto con el que se compara esta bicicleta.
     * @return true si ambas bicicletas tienen el mismo identificador,
     * false en caso contrario.
     */
    @Override
    public boolean equals(Object otro)
    {
        boolean resultado;

        // Si ambos objetos son el mismo, son iguales.
        if (this == otro) {
            resultado = true;
        } else if (otro == null) {
            resultado = false;
        } else if (!(otro instanceof ElectricBike)) {
            resultado = false;
        } else {
            // Se convierte el objeto para acceder a su identificador.
            ElectricBike otra = (ElectricBike) otro;

            // Se comprueba si ambas bicicletas tienen el mismo identificador.
            resultado = this.idBike.equals(otra.idBike);
        }

        return resultado;
    }

    /**
     * Calcula el código hash de la bicicleta eléctrica
     * a partir de su identificador.
     *
     * @return Código hash del identificador de la bicicleta.
     */
    @Override
    public int hashCode()
    {
        return idBike.hashCode();
    }

    // ==================================================
    // TOSTRING
    // ==================================================

    /**
     * Devuelve una representación detallada de la bicicleta eléctrica.
     *
     * @return Una cadena que contiene los datos de la bicicleta.
     */
    @Override
    public String toString()
    {
        return "(ElectricBike: " + idBike + ", "
            + batteryCapacity + "wh, "
            + batteryLevel + "wh, "
            + chargesCount + ", "
            + chargestCost + "€, "
            + idleCount + ", "
            + getStringRoute() + ")";
    }
}