import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Gestiona la creación y ejecución de una simulación de bicicletas
 * eléctricas, estaciones y puntos de recarga.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026
 */
public class EBikeDemo
{
    /** Tamaño máximo del mapa en el eje horizontal. */
    public static final int MAXX = 20;

    /** Tamaño máximo del mapa en el eje vertical. */
    public static final int MAXY = 20;

    /** Número de turnos de la simulación. */
    public static final int MAXSTEPS = 50;

    /** Empresa que gestiona las bicicletas y las estaciones. */
    private EBCompany company;

    /** Bicicletas que participan en la simulación. */
    private List<ElectricBike> bikes;

    /** Estaciones que forman la red de recarga. */
    private List<BikeStation> stations;

    /** Escenario predeterminado cuando no se indica otro al ejecutar. */
    private static final DemoType DEMO = DemoType.SIMPLE;

    /** Escenario utilizado por esta instancia de la demostración. */
    private final DemoType demo;

    /**
     * Construye la demostración y prepara el escenario seleccionado.
     */
    public EBikeDemo()
    {
        // Se delega en el constructor que recibe el escenario.
        this(DEMO);
    }

    /**
     * Construye la demostración para el escenario indicado.
     *
     * @param demo escenario que se ejecutará
     * @throws NullPointerException si el escenario es null
     */
    public EBikeDemo(DemoType demo)
    {
        // Se valida y almacena el escenario antes de preparar los datos.
        if (demo == null) {
            throw new NullPointerException("El escenario no puede ser null");
        }
        this.demo = demo;

        // Se obtiene la instancia única de la empresa.
        company = EBCompany.getInstance("EBBike Cáceres");

        // Se inicializan las colecciones propias de la demostración.
        bikes = new ArrayList<ElectricBike>();
        stations = new ArrayList<BikeStation>();

        // Se prepara el estado inicial.
        prepararEscenario();
    }

    /**
     * Ejecuta la simulación durante el número de turnos establecido.
     */
    public void run()
    {
        // Se ejecutan los turnos en orden creciente.
        run(MAXSTEPS);
    }

    /**
     * Ejecuta la simulación durante un número concreto de turnos.
     *
     * @param numberOfSteps número de turnos que se ejecutarán
     */
    public void run(int numberOfSteps)
    {
        // Se evita ejecutar un número negativo de turnos.
        if (numberOfSteps < 0) {
            throw new IllegalArgumentException(
                "El número de turnos no puede ser negativo");
        }

        // Se ejecuta cada turno de la simulación.
        for (int step = 0; step < numberOfSteps; step++) {
            step(step);
        }

        // Se muestra el estado final después del último turno.
        showFinalInfo();
    }

    /**
     * Ejecuta un turno para todas las bicicletas en orden de identificador.
     *
     * @param step número del turno actual
     */
    public void step(int step)
    {
        // Se recorren las bicicletas en el orden establecido por idBike.
        for (ElectricBike eb : bikes) {
            // Se guardan los contadores anteriores para detectar recargas.
            int chargesBefore = eb.getChargesCount();
            int whBefore = eb.getWsCharged();
            float costBefore = eb.getChargestCost();

            // La bicicleta ejecuta su comportamiento durante este turno.
            eb.act(step);

            // Se muestra un mensaje si la bicicleta acaba de recargar.
            if (eb.getChargesCount() > chargesBefore) {
                mostrarRecarga(eb, step, whBefore, costBefore);
            }

            // Se informa de la llegada únicamente en el turno en que ocurre.
            if (eb.getArrivingStep() == step && eb.getArrivingStep() >= 0) {
                String etiquetaLlegada = eb instanceof PriorityEB
                    ? eb.getClass().getSimpleName()
                    : obtenerIdentificacionBicicleta(eb);
                System.out.println("(step: " + step + " - "
                    + etiquetaLlegada + " at target destination ********)");
            }

            // Se imprime el estado de la bicicleta después de actuar.
            System.out.println("(step: " + step + " - "
                + obtenerRepresentacionBicicleta(eb).substring(1));
        }
    }

    /**
     * Muestra los datos de una recarga recién realizada.
     *
     * @param eb bicicleta que ha recargado
     * @param step turno en el que se ha realizado la recarga
     * @param whBefore energía acumulada antes de recargar
     * @param costBefore coste acumulado antes de recargar
     */
    private void mostrarRecarga(ElectricBike eb, int step,
                                int whBefore, float costBefore)
    {
        // Se recupera el último dock registrado por la bicicleta.
        Dock dock = getLastDock(eb);

        // Se calculan la energía y el coste correspondientes a esta recarga.
        int whCharged = eb.getWsCharged() - whBefore;
        // Se calcula el coste de esta recarga, no la diferencia entre
        // dos acumulados float que puede perder precisión.
        float cost = dock == null ? 0.0f : dock.calculateChargingCost(whCharged);

        // Se muestra el mensaje con el tipo real de bicicleta.
        if (dock != null) {
            System.out.println(">>>>(step: " + step + " - "
                + obtenerIdentificacionBicicleta(eb) + " recharges: "
                + whCharged + "wh at dock: " + dock.getIdDock()
                + " with cost: " + cost + "€ ********)");
        }
    }

    /**
     * Obtiene el último dock utilizado por una bicicleta.
     *
     * @param eb bicicleta de la que se consulta el historial
     * @return último dock almacenado o null si todavía no ha recargado
     */
    private Dock getLastDock(ElectricBike eb)
    {
        Dock resultado = null;
        List<Dock> historial = eb.getRechargeHistory();

        // Se obtiene el último elemento según el orden cronológico.
        if (!historial.isEmpty()) {
            resultado = historial.get(historial.size() - 1);
        }

        return resultado;
    }

    /**
     * Reinicia la compañía y reconstruye todos los elementos del escenario.
     */
    public void reset()
    {
        // Se reconstruye el escenario desde su estado inicial.
        prepararEscenario();
    }

    /**
     * Limpia y vuelve a construir el escenario completo.
     */
    private void prepararEscenario()
    {
        // Se eliminan los elementos de la ejecución anterior.
        bikes.clear();
        stations.clear();
        company.reset();

        // Se crean y registran los elementos en el orden requerido.
        createElectricBikes();
        createStations();
        createDocks();
        configureRoutes();

        // Se muestra la información antes de iniciar la simulación.
        showInitialInfo();
    }

    /**
     * Crea las bicicletas del escenario y las registra en la compañía.
     */
    private void createElectricBikes()
    {
        // Se utilizan las diez configuraciones definidas para los escenarios.
        Location[] locations = {
            new Location(1, 1), new Location(1, 1),
            new Location(1, 19), new Location(1, 19),
            new Location(19, 1), new Location(19, 1),
            new Location(10, 19), new Location(19, 10),
            new Location(10, 10), new Location(10, 10)
        };

        Location[] targets = {
            new Location(20, 20), new Location(20, 20),
            new Location(19, 1), new Location(19, 1),
            new Location(1, 19), new Location(1, 19),
            new Location(19, 10), new Location(10, 19),
            new Location(10, 20), new Location(20, 10)
        };

        // Se crean tantas bicicletas como indique el escenario seleccionado.
        for (int i = 0; i < demo.getNumBikesToCreate(); i++) {
            BikeTier tier = BikeTier.values()[i % BikeTier.numTiers()];
            int capacity = (i + 1) * (20 - i);
            ElectricBike eb = crearBicicleta(tier, locations[i],
                targets[i], "EBCC" + i, capacity);

            // La compañía y la demo mantienen la misma flota.
            company.addElectricBike(eb);
            bikes.add(eb);
        }

        // Se mantiene el orden creciente por identificador.
        Collections.sort(bikes, new ComparatorEBPlate());
    }

    /**
     * Crea una bicicleta y su estrategia según la categoría indicada.
     *
     * @param tier categoría de la bicicleta
     * @param location ubicación inicial
     * @param target destino final
     * @param id identificador de la bicicleta
     * @param capacity capacidad de batería
     * @return bicicleta concreta con su estrategia asignada
     */
    private ElectricBike crearBicicleta(BikeTier tier, Location location,
                                        Location target, String id,
                                        int capacity)
    {
        ElectricBike resultado;

        // Se instancia la clase concreta correspondiente a la categoría.
        switch (tier) {
            case PRIORITY:
                resultado = new PriorityEB(company, location, target, id, capacity);
                resultado.setRechargingStrategy(new PriorityRechargingStrategy());
                break;
            case COMMON:
                resultado = new CommonEB(company, location, target, id, capacity);
                resultado.setRechargingStrategy(new CommonRechargingStrategy());
                break;
            case URBAN:
                resultado = new UrbanEB(company, location, target, id, capacity);
                resultado.setRechargingStrategy(new UrbanRechargingStrategy());
                break;
            case PREMIUM:
                resultado = new PremiumEB(company, location, target, id, capacity);
                resultado.setRechargingStrategy(new PremiumRechargingStrategy());
                break;
            default:
                throw new IllegalArgumentException(
                    "Categoría de bicicleta no válida");
        }

        return resultado;
    }
    private void showInitialInfo()
    {
        // Se muestra el nombre de la compañía.
        System.out.println("( Compañía " + company.getName() + " )");
        System.out.println("(-------------------)");
        System.out.println("( Electric Bikes )");
        System.out.println("(-------------------)");

        // Se muestran las bicicletas en orden creciente por identificador.
        for (ElectricBike eb : bikes) {
            System.out.println(obtenerRepresentacionBicicleta(eb));
        }

        System.out.println("(-------------------)");
        System.out.println("( Bike Stations )");
        System.out.println("(-------------------)");

        // Cada estación ya contiene los docks ordenados por ComparatorDocks.
        for (BikeStation station : stations) {
            System.out.println(station);
            for (Dock dock : station.getDocks()) {
                System.out.println(obtenerRepresentacionDock(dock));
            }
        }

        System.out.println("(------------------)");
        System.out.println("( Simulation start )");
        System.out.println("(------------------)");
    }
       /**
     * Muestra la información final de bicicletas y estaciones.
     */
    private void showFinalInfo()
    {
        System.out.println("(-------------------)");
        System.out.println("( Final information )");
        System.out.println("(-------------------)");
        System.out.println("(-------------------)");
        System.out.println("( Electric Bikes )");
        System.out.println("(-------------------)");

        // Se ordenan por turno de llegada y después por identificador.
        Collections.sort(bikes, new ComparatorEBArrivingStep());

        // Se muestran todos los docks utilizados, incluidos los repetidos.
        for (ElectricBike eb : bikes) {
            System.out.println(obtenerRepresentacionBicicleta(eb));

            // Se consulta el historial cronológico de recargas.
            for (Dock dock : eb.getRechargeHistory()) {
                System.out.println("(Dock: " + dock.getIdDock() + ")");
            }
        }

        System.out.println("(-------------------)");
        System.out.println("( Bike Stations )");
        System.out.println("(-------------------)");

        // Se ordenan las estaciones por número de bicicletas recargadas.
        Collections.sort(stations, new ComparatorBikeStationNumerRecharged());

        // Se muestran estaciones, docks y todos sus eventos de recarga.
        for (BikeStation station : stations) {
            System.out.println(station);
            for (Dock dock : station.getDocks()) {
                System.out.println(obtenerRepresentacionDock(dock));

                // Se conserva cada uso del dock, incluso si una bicicleta se repite.
                for (ElectricBike eb : dock.getRechargeHistory()) {
                    System.out.println(obtenerRepresentacionBicicleta(eb));
                }
            }
        }

        // Se muestra el registro global de recargas de la compañía.
        showCompanyInfo();
    }
/**
 * Método principal que inicia la ejecución del programa.
 * Crea el entorno de demostración y pone en marcha la simulación.
 *
 * @param args Argumentos que se pueden recibir desde la línea de comandos.
 */
public static void main(String[] args)
{
    // Creamos el objeto encargado de gestionar la demostración.
    EBikeDemo demo = new EBikeDemo();

    // Iniciamos la ejecución de la simulación.
    demo.run();
}
}