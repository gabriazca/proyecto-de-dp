import java.util.Set;
import java.util.LinkedHashSet;

/**
 * Modela el funcionamiento de una empresa de bicicletas eléctricas (EB).
 * Gestiona una flota de {@link ElectricBike} y una red de {@link BikeStation}.
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @author DP classes
 * @version 2026.10.13
 */
public class EBCompany
{
    // ==================================================
    // ATRIBUTOS
    // ==================================================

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

    // ==================================================
    // CONSTRUCTOR
    // ==================================================

    /**
     * Constructor de objetos de la clase EBCompany.
     * @param name Nombre de la empresa.
     * @throws NullPointerException Si el nombre de la empresa es null.
     */
    public EBCompany(String name)
    {
        // Se comprueba que el nombre de la empresa no sea nulo.
        if (name == null) {
            throw new NullPointerException(
                "El nombre de la empresa no puede ser null");
        }

        this.name = name;

        // Se inicializan las colecciones vacías.
        subscribedBikes = new LinkedHashSet<>();
        stations = new LinkedHashSet<>();
    }

    // ==================================================
    // GETTERS
    // ==================================================

    /**
     * Obtiene el nombre de la empresa.
     * @return Nombre identificativo de la empresa.
     */
    public String getName()
    {
        return name;
    }

    /**
     * Obtiene el número total de estaciones que gestiona la empresa.
     * @return Número total de estaciones.
     */
    public int getNumberOfStations()
    {
        // Se devuelve el número de elementos de la colección.
        return stations.size();
    }

    /**
     * Obtiene el número de bicicletas eléctricas suscritas a la empresa.
     * @return Número total de bicicletas suscritas.
     */
    public int getNumberOfSubscribedBikes()
    {
        return subscribedBikes.size();
    }
    
    /**
     * Obtiene una BikeStation mediante su identificador único.
     * @param id Identificador de la estación que se quiere buscar.
     * @return La BikeStation cuyo identificador coincide,
     * o null si no se encuentra.
     */
    public BikeStation getBikeStation(String id)
    {
        BikeStation resultado = null;

        // Se recorren las estaciones hasta encontrar el identificador.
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
     * @param location Ubicación de la estación que se quiere buscar.
     * @return La BikeStation que se encuentra en esa ubicación,
     * o null si no se encuentra.
     */
    public BikeStation getBikeStation(Location location)
    {
        BikeStation resultado = null;

        // Se recorren las estaciones buscando la ubicación indicada.
        for (BikeStation station : stations) {
            if (station.getLocation().equals(location)) {
                resultado = station;
                break;
            }
        }

        return resultado;
    }

    // ==================================================
    // MÉTODOS
    // ==================================================

    /**
     * Añade una ElectricBike a la flota de la empresa.
     * @param bike Bicicleta eléctrica que se quiere añadir.
     */
    public void addElectricBike(ElectricBike bike)
    {
        // Solo se añaden bicicletas que no sean nulas.
        if (bike != null) {
            subscribedBikes.add(bike);
        }
    }

    /**
     * Añade una BikeStation a la red de estaciones de la empresa.
     * @param station Estación de bicicletas que se quiere añadir.
     */
    public void addBikeStation(BikeStation station)
    {
        // Solo se añaden estaciones que no sean nulas.
        if (station != null) {
            stations.add(station);
        }
    }

    /**
     * Elimina todas las bicicletas y estaciones gestionadas,
     * dejando la empresa en un estado vacío.
     */
    public void reset()
    {
        // Se vacían ambas colecciones.
        subscribedBikes.clear();
        stations.clear();
    }
    /**
     * Notifica que se ha producido una recarga en un dock.
     * @param dock Dock en el que se ha realizado la recarga.
     */
     public void notifyRecharge(Dock dock)
    {
    System.out.println("Se ha realizado una recarga en el dock "
        + dock.getIdDock());
    }  

    // ==================================================
    // EQUALS Y HASHCODE
    // ==================================================

    /**
     * Comprueba si dos empresas son iguales.
     * Dos empresas son iguales si tienen el mismo nombre.
     * @param otro Objeto con el que se compara esta empresa.
     * @return true si ambas empresas tienen el mismo nombre,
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
        } else if (!(otro instanceof EBCompany)) {
            resultado = false;
        } else {
            // Se convierte el objeto para acceder a su nombre.
            EBCompany otra = (EBCompany) otro;

            // Se comprueba si ambas empresas tienen el mismo nombre.
            resultado = this.name.equals(otra.name);
        }

        return resultado;
    }

    /**
     * Calcula el código hash de la empresa a partir de su nombre.
     * @return Código hash del nombre de la empresa.
     */
    @Override
    public int hashCode()
    {
        return name.hashCode();
    }
}