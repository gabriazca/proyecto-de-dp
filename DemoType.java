/**
 * Enumeración que define los tipos de escenarios de demostración
 * preconfigurados para la simulación. Cada tipo especifica el número
 * de bicicletas, estaciones y docks que se crearán.
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @author Clases de DP
 * @version 2025.20.10
 */
public enum DemoType
{
    /** Escenario simple: 2 bicicletas, 4 estaciones y 4 docks por estación. */
    SIMPLE ("SIMPLE DEMO", 2, 4, 4),

    /** Escenario medio: 5 bicicletas, 4 estaciones y 4 docks por estación. */
    MEDIUM ("MEDIUM DEMO", 5, 4, 4),

    /** Escenario avanzado: 8 bicicletas, 4 estaciones y 4 docks por estación. */
    ADVANCED ("ADVANCED DEMO", 8, 4, 4);

    /** Nombre descriptivo del escenario. */
    private String name;

    /** Número de bicicletas que se van a crear. */
    private int numBikesToCreate;

    /** Número de estaciones que se van a crear. */
    private int numStationsToCreate;

    /** Número de docks que se crearán en cada estación. */
    private int numDocksToCreate;

    /**
     * Constructor de los tipos de demostración.
     * @param name Nombre descriptivo.
     * @param numBikesToCreate Número de bicicletas.
     * @param numStationsToCreate Número de estaciones.
     * @param numDocksToCreate Número de docks por estación.
     */
    DemoType(String name, int numBikesToCreate, int numStationsToCreate, int numDocksToCreate){
        this.name = name;
        this.numBikesToCreate = numBikesToCreate;
        this.numStationsToCreate = numStationsToCreate;
        this.numDocksToCreate = numDocksToCreate;
    }

    /**
     * @return El nombre descriptivo de la demostración.
     */
    public String getName(){
        return name;
    }

    /**
     * @return El número de bicicletas que se crearán en este escenario.
     */
    public int getNumBikesToCreate(){
        return numBikesToCreate;
    }

    /**
     * @return El número de estaciones que se crearán en este escenario.
     */
    public int getNumStationsToCreate(){
        return numStationsToCreate;
    }

    /**
     * @return El número de docks que se crearán en cada estación.
     */
    public int getNumDocksToCreate(){
        return numDocksToCreate;
    }
}