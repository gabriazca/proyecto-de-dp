
import java.util.Set;
import java.util.TreeSet;
import java.util.Iterator;
import java.util.HashSet;
import java.util.Collections;

/**
 * Modela una estación de carga de vehículos eléctricos.
 * Una estación de carga contiene varias unidades {@link Dock}.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @author Clases DP
 * @version 2026.10.13
 */
public class BikeStation
{
    // ==================================================
    // ATRIBUTOS
    // ==================================================

    /**
     * Identificador único de la estación.
     */
    private String idStation;

    /**
     * Posición de la estación en la ciudad.
     */
    private Location location;

    /**
     * Colección de docks ordenados según su comparador.
     */
    private Set<Dock> docks;

    // ==================================================
    // CONSTRUCTORES
    // ==================================================

    /**
     * Constructor de los objetos de la clase BikeStation.
     * Inicializa la colección de docks vacía.
     */
    public BikeStation()
    {
        docks = new TreeSet<>(new ComparatorDocks());
    }

    /**
     * Constructor de los objetos de la clase BikeStation.
     *
     * @param identificador Identificador de la estación.
     * @param ubicacion Ubicación de la estación.
     * @throws IllegalArgumentException Si el identificador no es válido.
     * @throws NullPointerException Si la ubicación es null.
     */
    public BikeStation(String identificador, Location ubicacion)
    {
        validarIdentificador(identificador);

        if (ubicacion == null) {
            throw new NullPointerException(
                "El valor de ubicación no puede ser null");
        }

        idStation = identificador;
        location = ubicacion;
        docks = new TreeSet<>(new ComparatorDocks());
    }

    // ==================================================
    // MÉTODOS PRIVADOS
    // ==================================================

    /**
     * Comprueba que el identificador tenga dos letras
     * seguidas de dos números.
     *
     * @param identificador Identificador que se desea comprobar.
     * @throws IllegalArgumentException Si no cumple el formato.
     */
    private void validarIdentificador(String identificador)
    {
        if (identificador == null ||
            !identificador.matches("[A-Za-z]{2}[0-9]{2}")) {

            throw new IllegalArgumentException(
                "Identificador introducido no válido: " + identificador);
        }
    }

    // ==================================================
    // GETTERS Y SETTERS
    // ==================================================

    /**
     * @return La colección de docks de la estación.
     */
    public Set<Dock> getDocks()
    {
        return Collections.unmodifiableSet(docks);
    }

    /**
     * @return El identificador único de la estación.
     */
    public String getIdentificador()
    {
        return idStation;
    }

    /**
     * @return La ubicación de la estación.
     */
    public Location getLocation()
    {
        return location;
    }

    /**
     * Devuelve la posición de un dock dentro de la estación.
     *
     * @param dock Dock cuya posición queremos conocer.
     * @return Posición del dock.
     */
    public int getDockPosition(Dock dock)
    {
        int position = 0;
        boolean found = false;

        for (Dock current : docks) {
            if (!found) {
                if (current.equals(dock)) {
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
     * Obtiene un dock a partir de su identificador.
     *
     * @param identificador Identificador del dock.
     * @return El dock encontrado o null si no existe.
     */
    public Dock getDock(String identificador)
    {
        Dock resultado = null;
        boolean encontrado = false;

        Iterator<Dock> it = docks.iterator();

        while (it.hasNext() && !encontrado) {
            Dock dock = it.next();

            if (dock.getIdDock().equals(identificador)) {
                resultado = dock;
                encontrado = true;
            }
        }

        return resultado;
    }

    /**
     * Obtiene el primer dock libre de la estación.
     *
     * @return Un dock libre o null si no hay ninguno.
     */
    public Dock getDockLibre()
    {
        Dock resultado = null;
        boolean encontrado = false;

        Iterator<Dock> it = docks.iterator();

        while (it.hasNext() && !encontrado) {
            Dock dock = it.next();

            if (dock.isFree()) {
                resultado = dock;
                encontrado = true;
            }
        }

        return resultado;
    }

    /**
     * Establece la ubicación actual de la estación.
     *
     * @param ubicacion Nueva ubicación.
     * @throws NullPointerException Si la ubicación es null.
     */
    public void setUbicacion(Location ubicacion)
    {
        if (ubicacion == null) {
            throw new NullPointerException(
                "La ubicación no puede ser null");
        }

        location = ubicacion;
    }

    // ==================================================
    // MÉTODOS
    // ==================================================

    /**
     * Devuelve el número total de bicicletas distintas
     * recargadas en los docks de la estación.
     *
     * @return Número total de bicicletas recargadas.
     */
    public int getNumberEVRecharged()
    {
        Set<ElectricBike> bikes = new HashSet<>();

        for (Dock dock : docks) {
            bikes.addAll(dock.getBikesRecharged());
        }

        return bikes.size();
    }

    /**
     * Añade un nuevo dock a la estación.
     *
     * @param darsena Dock que se desea añadir.
     * @throws NullPointerException Si el dock es null.
     */
    public void anadirDock(Dock darsena)
    {
        if (darsena == null) {
            throw new NullPointerException(
                "El dock no puede ser null");
        }

        docks.add(darsena);
    }

    /**
     * Comprueba la igualdad entre estaciones.
     *
     * @param otro Objeto con el que se compara.
     * @return true si tienen el mismo identificador.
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
        else if (!(otro instanceof BikeStation)) {
            resultado = false;
        }
        else {
            BikeStation otra = (BikeStation) otro;
            resultado = idStation.equals(otra.idStation);
        }

        return resultado;
    }

    /**
     * Calcula el código hash de la estación.
     *
     * @return Código hash basado en el identificador.
     */
    @Override
    public int hashCode()
    {
        return idStation.hashCode();
    }

    /**
     * Devuelve una representación textual de la estación.
     *
     * @return Representación textual de la estación.
     */
    @Override
    public String toString()
    {
        return "(BikeStation: " + getIdentificador() + ", "
            + getNumberEVRecharged() + ", " + getLocation() + ")";
    }
}
