import java.util.Set;
import java.util.TreeSet;
import java.util.Iterator;
import java.util.HashSet;
import java.util.Collections;
import java.util.*;


/**
 * Modela una estación de carga de vehículos eléctricos.
 * Una estación de carga contiene varias unidades {@link Dock}.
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
     * Identificador único de la estación, compuesto por 4 caracteres:
     * los 2 primeros son letras que indican la ciudad a la que pertenece
     * la estación y los 2 últimos son dígitos que identifican la estación
     * dentro de dicha ciudad.
     * Ejemplo: CC01.
     */
    private String idStation;

    /**
     * Posición de la estación en la ciudad.
     */
    private Location location;

    /**
     * Colección de docks de la estación, ordenados según
     * su velocidad de carga, tarifa e identificador.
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
        // Se crea un TreeSet para mantener los docks ordenados.
        docks = new TreeSet<>(new ComparatorDocks());
    }

    /**
     * Constructor de los objetos de la clase BikeStation.
     * @param identificador Identificador de la estación. Debe tener 4 caracteres.
     * @param ubicacion Ubicación de la estación. No puede ser null.
     * @throws NullPointerException Si el identificador o la ubicación son null.
     *@throws IllegalArgumentException Si el identificador no cumple el formato AA00 o no tiene 
     * el tamaño indicado o es null
     */
    public BikeStation(String identificador, Location ubicacion)
    {
        // Se comprueba que el identificador sea válido.
        if (identificador == null || identificador.length() != 4) {
            throw new IllegalArgumentException(
                "Identificador introducido no válido: " + identificador);
        }

        // La estación debe tener una ubicación válida.
        if (ubicacion == null) {
            throw new NullPointerException(
                "El valor de ubicación no puede ser null");
        }
        //Mejora usamos matches
        //para que ademas el identificador cumpla con la funcion de que tenga dos letra
        // y dos numeros 

        
        idStation = identificador;
        location = ubicacion;

        // Se inicializa la colección manteniendo el orden de los docks.
        docks = new TreeSet<>(new ComparatorDocks());
    }

    // ==================================================
    // GETTERS Y SETTERS
    // ==================================================

    /**
     * @return La colección de docks que tiene la estación.
     */
    public Set<Dock> getDocks()
    {
       //Usamos una mejorea poniendo un collections 
       //con unmodifiable para que no puedan modificar la colection excepto la propia clase BikeStation
        return Collections.unmodifiableSet(docks);
    }

    /**
     * @return El identificador único de la estación de carga.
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
     * Obtiene un objeto de tipo Dock de la colección docks.
     * @param identificador Identificador del dock que se desea obtener.
     * @return Un objeto de tipo Dock, o null si no se encuentra.
     */
    public Dock getDock(String identificador)
    {
        Dock resultado = null;
        boolean encontrado = false;

        // Se recorre la colección hasta encontrar el dock buscado.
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
     * Obtiene el primer {@link Dock} libre que se encuentre en la estación.
     * @return Un {@link Dock} libre, o null si no hay ninguno.
     */
    public Dock getDockLibre()
    {
        Dock resultado = null;
        boolean encontrado = false;

        // Se recorren los docks hasta encontrar uno disponible.
        Iterator<Dock> it = docks.iterator();

        while (it.hasNext() && !encontrado) {
            Dock dock = it.next();

            if (dock.isFree()) {
                encontrado = true;
                resultado = dock;
            }
        }

        return resultado;
    }

    /**
     * Establece la ubicación actual de la estación de carga.
     * @param ubicacion Dónde se encuentra. No puede ser null.
     * @throws NullPointerException Si la ubicación es null.
     */
    public void setUbicacion(Location ubicacion)
    {
        // Se evita asignar una ubicación nula.
        if (ubicacion == null) {
            throw new NullPointerException("La ubicación no puede ser null");
        }

        location = ubicacion;
    }

    // ==================================================
    // MÉTODOS
    // ==================================================

    /**
     * Devuelve el número total de bicicletas recargadas
     * en todos los docks de la estación. 
     * @return Número total de bicicletas recargadas.
     */
    public int getNumberEVRecharged(){
        //Si quieres contar con las bicletas sin repertir ninguna usamos hash 
        Set <ElectricBike> bikes = new HashSet<>();
        
        for(Dock dock : docks){
            
         bikes.addAll(dock.getBikesRecharged());     
       }
       int total = bikes.size();
       return total;
    }
    

    /**
     * Añade un nuevo {@link Dock} a la estación.
     * @param darsena El nuevo dock.
     * @throws NullPointerException Si el dock es null.
     */
    public void anadirDock(Dock darsena)
    {
        // No se permite añadir un dock nulo.
        if (darsena == null) {
            throw new NullPointerException("El dock no puede ser null");
        }

        // El TreeSet lo incorpora manteniendo el orden establecido.
        docks.add(darsena);
    }

    /**
     * Implementa la igualdad entre estaciones de bicicletas.
     * @param otro El objeto con el que se compara.
     * @return true si el otro objeto es una estación con el mismo identificador;
     *         false en caso contrario.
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
        } else if (!(otro instanceof BikeStation)) {
            resultado = false;
        } else {
            // Se convierte el objeto para comparar sus identificadores.
            BikeStation otra = (BikeStation) otro;
            resultado = this.idStation.equals(otra.idStation);
        }

        return resultado;
    }

    /**
     * Calcula el código hash de la estación.
     * @return El código hash basado en el identificador de la estación.
     */
    @Override
    public int hashCode()
    {
        int resultado;

        // Se utiliza el mismo atributo que en equals.
        resultado = idStation.hashCode();

        return resultado;
    }

    /**
     * Devuelve una representación textual de la estación,
     * incluyendo su identificador, el número de bicicletas
     * recargadas y su localización.
     * @return Una representación textual de la estación.
     */
    @Override
    public String toString()
    {
        return "(BikeStation: " + getIdentificador() + ", "
            + getNumberEVRecharged() + ", " + getLocation() + ")";
    }
}