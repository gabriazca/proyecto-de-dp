
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.TreeMap;

/**
 * Modela el funcionamiento de una empresa de bicicletas eléctricas (EB).
 * Gestiona una flota de {@link ElectricBike} y una red de {@link BikeStation}.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @author DP classes
 * @version 2026.12.14
 */
public class EBCompany
{
    // ==================================================
    // ATRIBUTOS
    // ==================================================

    /**
     * Única instancia de la empresa.
     */
    private static EBCompany instance;

    /**
     * Nombre identificativo de la empresa.
     */
    private String name;

    /**
     * Conjunto de bicicletas eléctricas que están suscritas a la empresa.
     */
    private Set<ElectricBike> subscribedBikes;

    /**
     * Conjunto de estaciones de bicicletas que gestiona la empresa.
     */
    private Set<BikeStation> stations;

    /**
     * Registro de los docks en los que se han realizado recargas
     * y de las bicicletas que han notificado dichas recargas.
     */
    private Map<Dock, Set<ElectricBike>> rechargeRegister;

    // ==================================================
    // CONSTRUCTOR
    // ==================================================

    /**
     * Constructor privado de EBCompany.
     * Inicializa los atributos y las colecciones de la empresa.
     *
     * @param name Nombre de la empresa.
     * @throws NullPointerException Si el nombre de la empresa es null.
     */
    private EBCompany(String name)
    {
        if (name == null) {
            throw new NullPointerException(
                "El nombre de la empresa no puede ser null");
        }

        this.name = name;

        // Se inicializan las colecciones vacías.
        subscribedBikes = new LinkedHashSet<>();
        stations = new LinkedHashSet<>();
        rechargeRegister = new TreeMap<Dock, Set<ElectricBike>>(
            new DockIdComparator());
    }

    // ==================================================
    // MÉTODO SINGLETON
    // ==================================================

    /**
     * Obtiene la única instancia de EBCompany.
     * Si todavía no existe, la crea.
     *
     * @param name Nombre de la empresa.
     * @return Única instancia de EBCompany.
     */
    public static EBCompany getInstance(String name)
    {
        if (instance == null) {
            instance = new EBCompany(name);
        }

        return instance;
    }

    // ==================================================
    // GETTERS
    // ==================================================

    /**
     * Obtiene el nombre de la empresa.
     *
     * @return Nombre identificativo de la empresa.
     */
    public String getName()
    {
        return name;
    }

    /**
     * Obtiene el número total de estaciones que gestiona la empresa.
     *
     * @return Número total de estaciones.
     */
    public int getNumberOfStations()
    {
        return stations.size();
    }

    /**
     * Obtiene el número de bicicletas eléctricas suscritas a la empresa.
     *
     * @return Número total de bicicletas suscritas.
     */
    public int getNumberOfSubscribedBikes()
    {
        return subscribedBikes.size();
    }

    /**
     * Obtiene una BikeStation mediante su identificador único.
     *
     * @param id Identificador de la estación que se quiere buscar.
     * @return La BikeStation cuyo identificador coincide,
     * o null si no se encuentra.
     */
    public BikeStation getBikeStation(String id)
    {
        BikeStation resultado = null;

        for (BikeStation station : stations) {
            if (station.getIdentificador().equals(id)) {
                resultado = station;
                break;
            }
        }

        return resultado;
    }

    /**
     * Obtiene el conjunto de estaciones gestionadas por la empresa.
     *
     * @return Conjunto de estaciones.
     */
    public Set<BikeStation> getStations()
    {
        return stations;
    }

    /**
     * Devuelve la posición de una estación dentro de la compañía.
     *
     * @param station Estación cuya posición queremos conocer.
     * @return Posición de la estación.
     */
    public int getStationPosition(BikeStation station)
    {
        int position = 0;
        boolean found = false;

        for (BikeStation current : stations) {
            if (!found) {
                if (current.equals(station)) {
                    found = true;
                }
                else {
                    position++;
                }
            }
        }

        return position;
    }

    /**
     * Obtiene una BikeStation mediante su ubicación.
     *
     * @param location Ubicación de la estación que se quiere buscar.
     * @return La BikeStation que se encuentra en esa ubicación,
     * o null si no se encuentra.
     */
    public BikeStation getBikeStation(Location location)
    {
        BikeStation resultado = null;

        for (BikeStation station : stations) {
            if (station.getLocation().equals(location)) {
                resultado = station;
                break;
            }
        }

        return resultado;
    }

    /**
     * Obtiene el registro de recargas de la empresa.
     *
     * @return Registro de docks y bicicletas que han notificado recargas.
     */
    public Map<Dock, Set<ElectricBike>> getRechargeRegister()
    {
        return rechargeRegister;
    }

    // ==================================================
    // MÉTODOS
    // ==================================================

    /**
     * Añade una ElectricBike a la flota de la empresa.
     *
     * @param bike Bicicleta eléctrica que se quiere añadir.
     */
    public void addElectricBike(ElectricBike bike)
    {
        if (bike != null) {
            subscribedBikes.add(bike);
        }
    }

    /**
     * Añade una BikeStation a la red de estaciones de la empresa.
     *
     * @param station Estación de bicicletas que se quiere añadir.
     */
    public void addBikeStation(BikeStation station)
    {
        if (station != null) {
            stations.add(station);
        }
    }

    /**
     * Elimina todas las bicicletas y estaciones gestionadas,
     * así como el registro de recargas de la empresa,
     * dejando la empresa en un estado vacío.
     */
    public void reset()
    {
        subscribedBikes.clear();
        stations.clear();
        rechargeRegister.clear();
    }

    /**
     * Registra una bicicleta que ha notificado una recarga
     * en un determinado dock.
     *
     * @param dock Dock donde se ha realizado la recarga.
     * @param eb Bicicleta que ha notificado la recarga.
     */
    public void notifyRecharge(Dock dock, ElectricBike eb)
    {
        if (dock == null || eb == null) {
            throw new IllegalArgumentException(
                "El dock y la bicicleta no pueden ser null");
        }

        if (!rechargeRegister.containsKey(dock)) {
            rechargeRegister.put(dock, new LinkedHashSet<ElectricBike>());
        }

        rechargeRegister.get(dock).add(eb);
    }

    // ==================================================
    // EQUALS Y HASHCODE
    // ==================================================

    /**
     * Comprueba si dos empresas son iguales.
     * Dos empresas son iguales si tienen el mismo nombre.
     *
     * @param otro Objeto con el que se compara esta empresa.
     * @return true si ambas empresas son iguales,
     * false en caso contrario.
     */
    @Override
    public boolean equals(Object otro)
    {
        boolean resultado;

        if (this == otro) {
            resultado = true;
        }
        else if (otro == null) {
            resultado = false;
        }
        else if (!(otro instanceof EBCompany)) {
            resultado = false;
        }
        else {
            EBCompany otra = (EBCompany) otro;
            resultado = this.name.equals(otra.name);
        }

        return resultado;
    }

    /**
     * Calcula el código hash de la empresa a partir de su nombre.
     *
     * @return Código hash del nombre de la empresa.
     */
    @Override
    public int hashCode()
    {
        return name.hashCode();
    }
}
