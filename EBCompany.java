
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.TreeMap;
import java.util.Collections;
import java.util.LinkedHashMap;

/**
 * Modela el funcionamiento de una empresa de bicicletas eléctricas (EB).
 * Gestiona una flota de ElectricBike y una red de BikeStation.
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
     * Única instancia de la compañía.
     */
    private static EBCompany companiaUnica;

    /**
     * Nombre identificativo de la empresa.
     */
    private String name;

    /**
     * Bicicletas suscritas a la empresa.
     */
    private Set<ElectricBike> subscribedBikes;

    /**
     * Estaciones gestionadas por la empresa.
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
     *
     * @param name Nombre de la empresa.
     * @throws NullPointerException Si el nombre es null.
     */
    private EBCompany(String name)
    {
        if (name == null) {
            throw new NullPointerException(
                "El nombre de la empresa no puede ser null");
        }

        this.name = name;
        subscribedBikes = new LinkedHashSet<>();
        stations = new LinkedHashSet<>();

        rechargeRegister = new TreeMap<Dock, Set<ElectricBike>>(
            new DockIdComparator());
    }

    // ==================================================
    // SINGLETON
    // ==================================================

    /**
     * Obtiene la única instancia de EBCompany.
     * Si todavía no existe, la crea.
     *
     * @param name Nombre de la empresa.
     * @return Única instancia de EBCompany.
     */
    public static synchronized EBCompany getInstance(String name)
    {
        if (companiaUnica == null) {
            companiaUnica = new EBCompany(name);
        }

        return companiaUnica;
    }

    // ==================================================
    // MÉTODOS PRIVADOS
    // ==================================================

    /**
     * Crea una copia del registro de recargas.
     * Las colecciones internas tampoco pueden modificarse
     * desde fuera de la compañía.
     *
     * @return Copia no modificable del registro.
     */
    private Map<Dock, Set<ElectricBike>> crearCopiaRegistro()
    {
        Map<Dock, Set<ElectricBike>> copia =
            new LinkedHashMap<>();

        for (Map.Entry<Dock, Set<ElectricBike>> entrada
                : rechargeRegister.entrySet()) {

            Set<ElectricBike> bicicletas =
                new LinkedHashSet<>(entrada.getValue());

            copia.put(
                entrada.getKey(),
                Collections.unmodifiableSet(bicicletas));
        }

        return Collections.unmodifiableMap(copia);
    }

    // ==================================================
    // GETTERS
    // ==================================================

    /**
     * Obtiene el nombre de la empresa.
     *
     * @return Nombre identificativo.
     */
    public String getName()
    {
        return name;
    }

    /**
     * Obtiene el número de estaciones gestionadas.
     *
     * @return Número total de estaciones.
     */
    public int getNumberOfStations()
    {
        return stations.size();
    }

    /**
     * Obtiene el número de bicicletas suscritas.
     *
     * @return Número total de bicicletas.
     */
    public int getNumberOfSubscribedBikes()
    {
        return subscribedBikes.size();
    }

    /**
     * Busca una estación mediante su identificador.
     *
     * @param id Identificador de la estación.
     * @return Estación encontrada o null si no existe.
     */
    public BikeStation getBikeStation(String id)
    {
        BikeStation resultado = null;
        boolean encontrada = false;

        for (BikeStation station : stations) {
            if (!encontrada &&
                station.getIdentificador().equals(id)) {

                resultado = station;
                encontrada = true;
            }
        }

        return resultado;
    }

    /**
     * Obtiene las estaciones gestionadas por la empresa.
     *
     * @return Conjunto no modificable de estaciones.
     */
    public Set<BikeStation> getStations()
    {
        return Collections.unmodifiableSet(stations);
    }

    /**
     * Devuelve la posición de una estación dentro de la compañía.
     *
     * @param station Estación cuya posición se busca.
     * @return Posición de la estación.
     */
    public int getStationPosition(BikeStation station)
    {
        int position = 0;
        boolean encontrada = false;

        for (BikeStation current : stations) {
            if (!encontrada) {
                if (current.equals(station)) {
                    encontrada = true;
                }
                else {
                    position++;
                }
            }
        }

        return position;
    }

    /**
     * Busca una estación mediante su ubicación.
     *
     * @param location Ubicación de la estación.
     * @return Estación encontrada o null si no existe.
     */
    public BikeStation getBikeStation(Location location)
    {
        BikeStation resultado = null;
        boolean encontrada = false;

        if (location != null) {
            for (BikeStation station : stations) {
                if (!encontrada &&
                    station.getLocation().equals(location)) {

                    resultado = station;
                    encontrada = true;
                }
            }
        }

        return resultado;
    }

    /**
     * Obtiene una copia no modificable del registro de recargas.
     *
     * @return Registro de recargas.
     */
    public Map<Dock, Set<ElectricBike>> getRechargeRegister()
    {
        return crearCopiaRegistro();
    }

    // ==================================================
    // GESTIÓN DE BICICLETAS Y ESTACIONES
    // ==================================================

    /**
     * Añade una bicicleta a la flota de la empresa.
     *
     * @param bike Bicicleta que se desea añadir.
     */
    public void addElectricBike(ElectricBike bike)
    {
        if (bike != null) {
            subscribedBikes.add(bike);
        }
    }

    /**
     * Añade una estación a la red de la empresa.
     *
     * @param station Estación que se desea añadir.
     */
    public void addBikeStation(BikeStation station)
    {
        if (station != null) {
            stations.add(station);
        }
    }

    /**
     * Elimina todas las bicicletas, estaciones y recargas
     * registradas, dejando la empresa vacía.
     */
    public void reset()
    {
        subscribedBikes.clear();
        stations.clear();
        rechargeRegister.clear();
    }

    // ==================================================
    // REGISTRO DE RECARGAS
    // ==================================================

    /**
     * Registra una bicicleta que ha notificado una recarga
     * en un determinado dock.
     *
     * @param dock Dock donde se ha realizado la recarga.
     * @param eb Bicicleta que ha notificado la recarga.
     * @throws IllegalArgumentException Si algún parámetro es null.
     */
    public void notifyRecharge(Dock dock, ElectricBike eb)
    {
        if (dock == null || eb == null) {
            throw new IllegalArgumentException(
                "El dock y la bicicleta no pueden ser null");
        }

        Set<ElectricBike> bicicletas = rechargeRegister.get(dock);

        if (bicicletas == null) {
            bicicletas = new LinkedHashSet<>();
            rechargeRegister.put(dock, bicicletas);
        }

        bicicletas.add(eb);
    }

    // ==================================================
    // EQUALS Y HASHCODE
    // ==================================================

    /**
     * Comprueba si dos empresas son iguales.
     * Dos empresas son iguales si tienen el mismo nombre.
     *
     * @param otro Objeto con el que se compara.
     * @return true si tienen el mismo nombre.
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
            resultado = name.equals(otra.name);
        }

        return resultado;
    }

    /**
     * Calcula el código hash de la empresa.
     *
     * @return Código hash del nombre.
     */
    @Override
    public int hashCode()
    {
        return name.hashCode();
    }
}
