
import java.util.Set;
import java.util.TreeSet;
import java.util.Iterator;
import java.util.Collections;

/**
 * Modela una estación de carga de vehículos eléctricos.
 * Una estación de carga contiene varias unidades {@link Dock}.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @author Clases DP
 * @version 2026.10.13
 */
public class BikeStation {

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
     * Construye una estación sin identificador ni ubicación.
     * Inicializa la colección de docks vacía.
     */
    public BikeStation() {

        // Se crea la colección ordenada de docks.
        inicializarDocks();
    }

    /**
     * Construye una estación con identificador y ubicación.
     *
     * @param identificador Identificador de la estación.
     * @param ubicacion Ubicación de la estación.
     * @throws IllegalArgumentException Si el identificador no es válido.
     * @throws NullPointerException Si la ubicación es null.
     */
    public BikeStation(String identificador, Location ubicacion) {

        // Se validan los datos antes de asignarlos.
        validarIdentificador(identificador);
        validarUbicacion(ubicacion);

        // Se guardan los datos de la estación.
        idStation = identificador;
        location = ubicacion;

        // Se inicializa la colección de docks.
        inicializarDocks();
    }

    // ==================================================
    // MÉTODOS PRIVADOS DE INICIALIZACIÓN
    // ==================================================

    /**
     * Inicializa la colección ordenada de docks.
     */
    private void inicializarDocks() {

        // Se utiliza ComparatorDocks para mantener el orden establecido.
        docks = new TreeSet<>(new ComparatorDocks());
    }

    // ==================================================
    // MÉTODOS PRIVADOS DE VALIDACIÓN
    // ==================================================

    /**
     * Comprueba que el identificador tenga dos letras
     * seguidas de dos números.
     *
     * @param identificador Identificador que se desea comprobar.
     * @throws IllegalArgumentException Si no cumple el formato.
     */
    private void validarIdentificador(String identificador) {

        // Se comprueba que el identificador siga el formato requerido.
        if (identificador == null
                || !identificador.matches("[A-Za-z]{2}[0-9]{2}")) {

            throw new IllegalArgumentException(
                "Identificador introducido no válido: " + identificador);
        }
    }

    /**
     * Comprueba que la ubicación de la estación no sea null.
     *
     * @param ubicacion Ubicación que se desea comprobar.
     * @throws NullPointerException Si la ubicación es null.
     */
    private void validarUbicacion(Location ubicacion) {

        // La estación necesita una ubicación válida.
        if (ubicacion == null) {
            throw new NullPointerException(
                "La ubicación no puede ser null");
        }
    }

    /**
     * Comprueba que el dock recibido no sea null.
     *
     * @param dock Dock que se desea comprobar.
     * @throws NullPointerException Si el dock es null.
     */
    private void validarDock(Dock dock) {

        // No se pueden añadir docks inexistentes.
        if (dock == null) {
            throw new NullPointerException(
                "El dock no puede ser null");
        }
    }

    /**
     * Comprueba que la bicicleta recibida no sea null.
     *
     * @param eb Bicicleta que se desea validar.
     * @throws NullPointerException Si la bicicleta es null.
     */
    private void validarBicicleta(ElectricBike eb) {

        // No se puede buscar un dock compatible con una bicicleta inexistente.
        if (eb == null) {
            throw new NullPointerException(
                "La bicicleta no puede ser null");
        }
    }

    // ==================================================
    // GETTERS Y SETTERS
    // ==================================================

    /**
     * Obtiene la colección de docks de la estación.
     *
     * @return Colección no modificable de docks.
     */
    public Set<Dock> getDocks() {

        // Se devuelve una vista que impide modificar la colección desde fuera.
        Set<Dock> resultado = Collections.unmodifiableSet(docks);

        return resultado;
    }

    /**
     * Obtiene el identificador único de la estación.
     *
     * @return Identificador de la estación.
     */
    public String getIdentificador() {

        // Se devuelve el identificador almacenado.
        String resultado = idStation;
        return resultado;
    }

    /**
     * Obtiene la ubicación de la estación.
     *
     * @return Ubicación de la estación.
     */
    public Location getLocation() {

        // Se devuelve la ubicación actual.
        Location resultado = location;
        return resultado;
    }

    /**
     * Devuelve la posición de un dock dentro de la estación.
     * La posición comienza en cero y sigue el orden del conjunto.
     *
     * @param dock Dock cuya posición queremos conocer.
     * @return Posición del dock.
     */
    public int getDockPosition(Dock dock) {

        // Se inicializa la posición y el indicador de búsqueda.
        int position = 0;
        boolean found = false;

        // Se recorren los docks hasta encontrar el solicitado.
        for (Dock current : docks) {

            if (!found) {

                // Si coincide, se termina la búsqueda.
                if (current.equals(dock)) {
                    found = true;

                } else {

                    // Si no coincide, se avanza una posición.
                    position++;
                }
            }
        }

        // Se devuelve la posición encontrada o el tamaño si no existe.
        int resultado = position;
        return resultado;
    }

    /**
     * Obtiene un dock a partir de su identificador.
     *
     * @param identificador Identificador del dock.
     * @return El dock encontrado o null si no existe.
     */
    public Dock getDock(String identificador) {

        // Se delega la búsqueda en el método auxiliar.
        Dock resultado = buscarDock(identificador);

        return resultado;
    }

    /**
     * Busca un dock mediante su identificador.
     *
     * @param identificador Identificador que se desea buscar.
     * @return Dock encontrado o null si no existe.
     */
    private Dock buscarDock(String identificador) {

        // Inicialmente no se ha encontrado ningún dock.
        Dock resultado = null;
        boolean encontrado = false;

        // Se crea un iterador para recorrer la colección.
        Iterator<Dock> it = docks.iterator();

        // Se continúa mientras queden elementos y no se haya encontrado.
        while (it.hasNext() && !encontrado) {

            Dock dock = it.next();

            // Se compara el identificador del dock con el solicitado.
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
    public Dock getDockLibre() {

        // Se busca el primer dock que esté disponible.
        Dock resultado = buscarDockLibre();

        return resultado;
    }

    /**
     * Obtiene el primer dock libre que admite la bicicleta indicada.
     * El recorrido respeta el orden establecido por ComparatorDocks.
     *
     * @param eb Bicicleta que necesita recargar.
     * @return Primer dock libre compatible o null si no existe.
     * @throws NullPointerException Si la bicicleta es null.
     */
    public Dock getFirstCompatibleDock(ElectricBike eb) {

        // Se valida la bicicleta antes de buscar compatibilidades.
        validarBicicleta(eb);

        Dock resultado = null;

        // Se recorren los docks hasta encontrar el primero compatible.
        Iterator<Dock> it = docks.iterator();

        while (it.hasNext() && resultado == null) {

            Dock dock = it.next();

            if (dock.isFree() && dock.isCompatible(eb)) {
                resultado = dock;
            }
        }

        return resultado;
    }

    /**
     * Obtiene el dock libre compatible cuyo coste por Wh sea menor.
     * En caso de empate, se aplican los criterios de ComparatorDocks.
     *
     * @param eb Bicicleta que necesita recargar.
     * @return Dock compatible más barato o null si no existe.
     * @throws NullPointerException Si la bicicleta es null.
     */
    public Dock getCheapestCompatibleDock(ElectricBike eb) {

        // Se valida la bicicleta antes de buscar compatibilidades.
        validarBicicleta(eb);

        Dock resultado = null;
        float lowestCost = Float.MAX_VALUE;
        ComparatorDocks comparator = new ComparatorDocks();

        // Se comparan los costes efectivos de todos los docks compatibles.
        for (Dock dock : docks) {

            if (dock.isFree() && dock.isCompatible(eb)) {

                float cost = dock.calculateChargingCost(1);
                int costComparison = Float.compare(cost, lowestCost);

                if (resultado == null || costComparison < 0
                        || (costComparison == 0
                        && comparator.compare(dock, resultado) < 0)) {

                    resultado = dock;
                    lowestCost = cost;
                }
            }
        }

        return resultado;
    }

    /**
     * Obtiene el dock libre compatible de mayor velocidad.
     * En caso de empate, se aplican los criterios de ComparatorDocks.
     *
     * @param eb Bicicleta que necesita recargar.
     * @return Dock compatible más rápido o null si no existe.
     * @throws NullPointerException Si la bicicleta es null.
     */
    public Dock getFastestCompatibleDock(ElectricBike eb) {

        // Se valida la bicicleta antes de buscar compatibilidades.
        validarBicicleta(eb);

        Dock resultado = null;
        ComparatorDocks comparator = new ComparatorDocks();

        // El comparador prioriza velocidad, tarifa e identificador.
        for (Dock dock : docks) {

            if (dock.isFree() && dock.isCompatible(eb)
                    && (resultado == null
                    || comparator.compare(dock, resultado) < 0)) {

                resultado = dock;
            }
        }

        return resultado;
    }

    /**
     * Recorre los docks hasta encontrar uno disponible.
     *
     * @return Dock libre o null si todos están ocupados.
     */
    private Dock buscarDockLibre() {

        // Inicialmente no se ha encontrado ningún dock libre.
        Dock resultado = null;
        boolean encontrado = false;

        // Se recorren los docks en el orden establecido.
        Iterator<Dock> it = docks.iterator();

        while (it.hasNext() && !encontrado) {

            Dock dock = it.next();

            // Se comprueba si el dock está disponible.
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
    public void setUbicacion(Location ubicacion) {

        // Se valida la nueva ubicación.
        validarUbicacion(ubicacion);

        // Se actualiza la ubicación de la estación.
        location = ubicacion;
    }

    // ==================================================
    // GESTIÓN DE BICICLETAS
    // ==================================================

    /**
     * Devuelve el número total de recargas realizadas
     * en todos los docks de la estación.
     *
     * @return Número total de recargas realizadas.
     */
    public int getNumberEVRecharged() {

        // Se obtiene la suma de las recargas de todos los docks.
        int resultado = obtenerNumeroRecargas();

        return resultado;
    }

    /**
     * Suma las recargas registradas en cada dock de la estación.
     *
     * @return Número total de recargas de la estación.
     */
    private int obtenerNumeroRecargas() {

        // Se inicializa el acumulador de recargas.
        int totalRecargas = 0;

        // Cada dock proporciona su propio número de recargas.
        for (Dock dock : docks) {
            totalRecargas = totalRecargas + dock.getNumerEVRecharged();
        }

        return totalRecargas;
    }

    // ==================================================
    // GESTIÓN DE DOCKS
    // ==================================================

    /**
     * Añade un nuevo dock a la estación.
     *
     * @param darsena Dock que se desea añadir.
     * @throws NullPointerException Si el dock es null.
     */
    public void anadirDock(Dock darsena) {

        // Se comprueba que el dock sea válido.
        validarDock(darsena);

        // Se incorpora al conjunto respetando su orden.
        docks.add(darsena);
    }

    // ==================================================
    // EQUALS Y HASHCODE
    // ==================================================

    /**
     * Comprueba la igualdad entre estaciones.
     * Dos estaciones son iguales si tienen el mismo identificador.
     *
     * @param otro Objeto con el que se compara.
     * @return true si tienen el mismo identificador.
     */
    @Override
    public boolean equals(Object otro) {

        // Se prepara el resultado de la comparación.
        boolean resultado;

        if (this == otro) {

            // Una estación siempre es igual a sí misma.
            resultado = true;

        } else if (otro == null) {

            // Una estación no puede ser igual a null.
            resultado = false;

        } else if (!(otro instanceof BikeStation)) {

            // Solo se comparan objetos de tipo BikeStation.
            resultado = false;

        } else {

            // Se convierte el objeto para acceder a su identificador.
            BikeStation otra = (BikeStation) otro;

            // La igualdad depende del identificador de la estación.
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
    public int hashCode() {

        // Se utiliza el mismo atributo que determina la igualdad.
        int resultado = idStation.hashCode();

        return resultado;
    }

    // ==================================================
    // TOSTRING
    // ==================================================

    /**
     * Devuelve una representación textual de la estación.
     *
     * @return Representación textual de la estación.
     */
    @Override
    public String toString() {

        // Se construye el texto con el identificador,
        // el número de recargas y la ubicación.
        String resultado = "(BikeStation: " + getIdentificador() + ", "
            + getNumberEVRecharged() + ", " + getLocation() + ")";

        return resultado;
    }
}
