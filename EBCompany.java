import java.util.Set;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.TreeMap;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ArrayList;

/**
 * Modela el funcionamiento de una empresa de bicicletas eléctricas.
 * Gestiona las bicicletas, las estaciones y el registro de recargas.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026.12.19
 */
public class EBCompany
{
    /** Única instancia de la compañía. */
    private static EBCompany companiaUnica;

    /** Nombre identificativo de la empresa. */
    private String name;

    /** Bicicletas suscritas a la empresa. */
    private Set<ElectricBike> subscribedBikes;

    /** Estaciones gestionadas por la empresa. */
    private Set<BikeStation> stations;

    /**
     * Registro de los docks y las bicicletas que aparecen
     * en el informe de recargas de la compañía.
     */
    private Map<Dock, List<ElectricBike>> rechargeRegister;

    /**
     * Constructor privado de EBCompany.
     *
     * @param name nombre de la empresa
     * @throws NullPointerException si el nombre es null
     */
    private EBCompany(String name)
    {
        // Se comprueba que la compañía tenga un nombre válido.
        if (name == null) {
            throw new NullPointerException(
                "El nombre de la empresa no puede ser null");
        }

        this.name = name;
        subscribedBikes = new LinkedHashSet<>();
        stations = new LinkedHashSet<>();

        // Se ordenan los docks por su identificador.
        rechargeRegister = new TreeMap<Dock, List<ElectricBike>>(
            new DockIdComparator());
    }

    /**
     * Obtiene la única instancia de EBCompany.
     * Si todavía no existe, la crea.
     *
     * @param name nombre de la empresa
     * @return única instancia de EBCompany
     */
    public static synchronized EBCompany getInstance(String name)
    {
        // Se crea la compañía únicamente cuando todavía no existe.
        if (companiaUnica == null) {
            companiaUnica = new EBCompany(name);
        }

        EBCompany resultado = companiaUnica;
        return resultado;
    }

    /**
     * Crea una copia independiente del registro de recargas.
     *
     * @return copia no modificable del registro
     */
    private Map<Dock, List<ElectricBike>> crearCopiaRegistro()
    {
        // Se crea un mapa independiente para proteger el registro interno.
        Map<Dock, List<ElectricBike>> copia = new LinkedHashMap<>();

        // Se copia cada lista para evitar modificaciones externas.
        for (Map.Entry<Dock, List<ElectricBike>> entrada
                : rechargeRegister.entrySet()) {

            List<ElectricBike> bicicletas =
                new ArrayList<>(entrada.getValue());

            // Se impide modificar la lista desde el exterior.
            copia.put(
                entrada.getKey(),
                Collections.unmodifiableList(bicicletas));
        }

        Map<Dock, List<ElectricBike>> resultado =
            Collections.unmodifiableMap(copia);

        return resultado;
    }

    /**
     * Obtiene el nombre de la empresa.
     *
     * @return nombre identificativo
     */
    public String getName()
    {
        String resultado = name;
        return resultado;
    }

    /**
     * Obtiene el número de estaciones gestionadas.
     *
     * @return número total de estaciones
     */
    public int getNumberOfStations()
    {
        int resultado = stations.size();
        return resultado;
    }

    /**
     * Obtiene el número de bicicletas suscritas.
     *
     * @return número total de bicicletas
     */
    public int getNumberOfSubscribedBikes()
    {
        int resultado = subscribedBikes.size();
        return resultado;
    }

    /**
     * Busca una estación mediante su identificador.
     *
     * @param id identificador de la estación
     * @return estación encontrada o null si no existe
     */
    public BikeStation getBikeStation(String id)
    {
        BikeStation resultado = null;
        boolean encontrada = false;

        // Se busca la estación por su identificador.
        for (BikeStation station : stations) {
            if (!encontrada
                    && station.getIdentificador().equals(id)) {
                resultado = station;
                encontrada = true;
            }
        }

        return resultado;
    }

    /**
     * Obtiene las estaciones gestionadas por la empresa.
     *
     * @return conjunto no modificable de estaciones
     */
    public Set<BikeStation> getStations()
    {
        // Se devuelve una vista que no permite modificar el conjunto.
        Set<BikeStation> resultado =
            Collections.unmodifiableSet(stations);

        return resultado;
    }

    /**
     * Devuelve la posición de una estación dentro de la compañía.
     *
     * @param station estación cuya posición se busca
     * @return posición de la estación
     */
    public int getStationPosition(BikeStation station)
    {
        int position = 0;
        boolean encontrada = false;

        // Se recorre el conjunto respetando su orden de registro.
        for (BikeStation current : stations) {
            if (!encontrada) {
                if (current.equals(station)) {
                    encontrada = true;
                } else {
                    position++;
                }
            }
        }

        int resultado = position;
        return resultado;
    }

    /**
     * Busca una estación mediante su ubicación.
     *
     * @param location ubicación de la estación
     * @return estación encontrada o null si no existe
     */
    public BikeStation getBikeStation(Location location)
    {
        BikeStation resultado = null;
        boolean encontrada = false;

        // Se comprueba que la ubicación recibida sea válida.
        if (location != null) {
            for (BikeStation station : stations) {
                if (!encontrada
                        && station.getLocation().equals(location)) {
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
     * @return registro de recargas
     */
    public Map<Dock, List<ElectricBike>> getRechargeRegister()
    {
        // Se devuelve una copia defensiva del registro.
        Map<Dock, List<ElectricBike>> resultado =
            crearCopiaRegistro();

        return resultado;
    }

    /**
     * Añade una bicicleta a la flota de la empresa.
     *
     * @param bike bicicleta que se desea añadir
     */
    public void addElectricBike(ElectricBike bike)
    {
        // Se ignoran referencias nulas.
        if (bike != null) {
            subscribedBikes.add(bike);
        }
    }

    /**
     * Añade una estación a la red de la empresa.
     *
     * @param station estación que se desea añadir
     */
    public void addBikeStation(BikeStation station)
    {
        // Se ignoran referencias nulas.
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
        // Se vacían todas las estructuras que mantienen el estado.
        subscribedBikes.clear();
        stations.clear();
        rechargeRegister.clear();
    }

    /**
     * Comprueba si el dock debe aparecer en el registro de empresa.
     *
     * @param dock dock que se desea comprobar
     * @return true si debe incluirse en el registro
     */
    private boolean debeRegistrarDock(Dock dock)
    {
        // Los docks prioritarios no aparecen en Company Info.
        boolean resultado = !(dock instanceof PriorityDock);

        return resultado;
    }

    /**
     * Comprueba si una bicicleta todavía no está registrada en un dock.
     *
     * @param bicicletas bicicletas ya registradas en el dock
     * @param eb bicicleta que se quiere registrar
     * @return true si la bicicleta todavía no aparece en la lista
     */
    private boolean noEstaRegistrada(List<ElectricBike> bicicletas,
                                     ElectricBike eb)
    {
        // Cada bicicleta debe aparecer una sola vez por cada dock.
        boolean resultado = !bicicletas.contains(eb);

        return resultado;
    }

    /**
     * Registra una bicicleta que ha notificado una recarga
     * en un determinado dock.
     *
     * Cada bicicleta aparece una sola vez por dock y el informe
     * no incluye los docks prioritarios.
     *
     * @param dock dock donde se ha realizado la recarga
     * @param eb bicicleta que ha notificado la recarga
     * @throws IllegalArgumentException si algún parámetro es null
     */
    public void notifyRecharge(Dock dock, ElectricBike eb)
    {
        // Se validan las referencias antes de modificar el registro.
        if (dock == null || eb == null) {
            throw new IllegalArgumentException(
                "El dock y la bicicleta no pueden ser null");
        }

        // Se excluyen los docks prioritarios del informe.
        if (debeRegistrarDock(dock)) {
            List<ElectricBike> bicicletas =
                rechargeRegister.get(dock);

            // Se crea la lista si el dock todavía no está registrado.
            if (bicicletas == null) {
                bicicletas = new ArrayList<>();
                rechargeRegister.put(dock, bicicletas);
            }

            // Se evita duplicar una bicicleta que ya usó este dock.
            if (noEstaRegistrada(bicicletas, eb)) {
                bicicletas.add(eb);
            }
        }
    }

    /**
     * Comprueba si dos empresas son iguales.
     * Dos empresas son iguales si tienen el mismo nombre.
     *
     * @param otro objeto con el que se compara
     * @return true si tienen el mismo nombre
     */
    @Override
    public boolean equals(Object otro)
    {
        boolean resultado;

        // Se comprueba primero si ambas referencias son idénticas.
        if (this == otro) {
            resultado = true;
        } else if (otro == null) {
            resultado = false;
        } else if (!(otro instanceof EBCompany)) {
            resultado = false;
        } else {
            EBCompany otra = (EBCompany) otro;
            resultado = name.equals(otra.name);
        }

        return resultado;
    }

    /**
     * Calcula el código hash de la empresa.
     *
     * @return código hash del nombre
     */
    @Override
    public int hashCode()
    {
        int resultado = name.hashCode();
        return resultado;
    }
}