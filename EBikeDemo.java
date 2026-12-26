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

    /** Escenario que utilizará el siguiente objeto creado por el main. */
    private static DemoType escenarioParaConstruir = DEMO;

    /** Escenario utilizado por esta instancia de la demostración. */
    private final DemoType demo;

    /**
     * Construye la demostración y prepara el escenario predeterminado.
     */
    public EBikeDemo()
    {
        // El escenario se define en la constante DEMO o se selecciona desde main.
        demo = escenarioParaConstruir;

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
        run(MAXSTEPS);
    }

    /**
     * Ejecuta la simulación durante un número concreto de turnos.
     *
     * @param numberOfSteps número de turnos que se ejecutarán
     */
    public void run(int numberOfSteps)
    {
        if (numberOfSteps < 0) {
            throw new IllegalArgumentException(
                "El número de turnos no puede ser negativo");
        }

        for (int step = 0; step < numberOfSteps; step++) {
            step(step);
        }

        showFinalInfo();
    }

    /**
     * Ejecuta un turno para todas las bicicletas.
     *
     * @param step número del turno actual
     */
    public void step(int step)
    {
        for (ElectricBike eb : bikes) {
            int chargesBefore = eb.getChargesCount();
            int whBefore = eb.getWsCharged();
            float costBefore = eb.getChargestCost();

            eb.act(step);

            if (eb.getChargesCount() > chargesBefore) {
                mostrarRecarga(eb, step, whBefore, costBefore);
            }

            if (eb.getArrivingStep() == step && eb.getArrivingStep() >= 0) {
                String etiquetaLlegada = eb instanceof PriorityEB
                    ? eb.getClass().getSimpleName()
                    : obtenerIdentificacionBicicleta(eb);

                System.out.println("(step: " + step + " - "
                    + etiquetaLlegada + " at target destination ********)");
            }

            System.out.println("(step: " + step + " - "
                + obtenerRepresentacionBicicleta(eb).substring(1));
        }
    }

    /**
     * Muestra los datos de una recarga recién realizada.
     *
     * @param eb bicicleta que ha recargado
     * @param step turno de la recarga
     * @param whBefore energía acumulada anteriormente
     * @param costBefore coste acumulado anteriormente
     */
    private void mostrarRecarga(ElectricBike eb, int step,
                                int whBefore, float costBefore)
    {
        Dock dock = getLastDock(eb);

        int whCharged = eb.getWsCharged() - whBefore;
        float cost = dock == null ? 0.0f
            : dock.calculateChargingCost(whCharged);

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
     * @param eb bicicleta consultada
     * @return último dock o null si todavía no ha recargado
     */
    private Dock getLastDock(ElectricBike eb)
    {
        Dock resultado = null;
        List<Dock> historial = eb.getRechargeHistory();

        if (!historial.isEmpty()) {
            resultado = historial.get(historial.size() - 1);
        }

        return resultado;
    }

    /**
     * Reinicia la compañía y reconstruye todos los elementos.
     */
    public void reset()
    {
        prepararEscenario();
    }

    /**
     * Limpia y vuelve a construir el escenario completo.
     */
    private void prepararEscenario()
    {
        bikes.clear();
        stations.clear();
        company.reset();

        createElectricBikes();
        createStations();
        createDocks();
        configureRoutes();

        showInitialInfo();
    }

    /**
     * Crea las bicicletas del escenario.
     */
    private void createElectricBikes()
    {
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

        for (int i = 0; i < demo.getNumBikesToCreate(); i++) {
            BikeTier tier = BikeTier.values()[i % BikeTier.numTiers()];
            int capacity = (i + 1) * (20 - i);

            ElectricBike eb = crearBicicleta(tier, locations[i],
                targets[i], "EBCC" + i, capacity);

            company.addElectricBike(eb);
            bikes.add(eb);
        }

        Collections.sort(bikes, new ComparatorEBPlate());
    }

    /**
     * Crea una bicicleta y su estrategia según la categoría.
     *
     * @param tier categoría de la bicicleta
     * @param location ubicación inicial
     * @param target destino final
     * @param id identificador de la bicicleta
     * @param capacity capacidad de batería
     * @return bicicleta creada
     */
    private ElectricBike crearBicicleta(BikeTier tier, Location location,
                                        Location target, String id,
                                        int capacity)
    {
        ElectricBike resultado;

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

    /**
     * Crea las estaciones y las registra en la compañía.
     */
    private void createStations()
    {
        Location[] locations = {
            new Location(5, 5), new Location(15, 15),
            new Location(5, 15), new Location(15, 5),
            new Location(10, 10)
        };

        for (int i = 0; i < demo.getNumStationsToCreate(); i++) {
            BikeStation station = new BikeStation("CC0" + i, locations[i]);
            company.addBikeStation(station);
            stations.add(station);
        }

        Collections.sort(stations, new ComparatorBikeStationId());
    }

    /**
     * Crea los docks correspondientes a cada estación.
     */
    private void createDocks()
    {
        int numberOfDocks = demo.getNumDocksToCreate();

        for (int stationIndex = 0; stationIndex < stations.size(); stationIndex++) {
            BikeStation station = stations.get(stationIndex);
            int stationPosition = stationIndex;

            for (int dockIndex = 0; dockIndex < numberOfDocks; dockIndex++) {
                String type = obtenerTipoDock(dockIndex, stationPosition,
                    numberOfDocks);

                int speed = obtenerVelocidadDock(type, dockIndex, stationIndex);
                float fee = (dockIndex + 1) * 0.20f;
                String id = station.getIdentificador() + "_00" + dockIndex;

                Dock dock = crearDock(type, id, speed, fee);
                station.anadirDock(dock);
            }
        }
    }

    /**
     * Determina el tipo de dock según su posición.
     *
     * @param dockIndex posición del dock
     * @param stationPosition posición de la estación
     * @param numberOfDocks número de docks
     * @return tipo de dock
     */
    private String obtenerTipoDock(int dockIndex, int stationPosition,
                                   int numberOfDocks)
    {
        int position = dockIndex % numberOfDocks;
        String resultado;

        if (position == stationPosition - 1) {
            resultado = "Solar";
        } else if (position == stationPosition) {
            resultado = "UltraFast";
        } else if (position == stationPosition + 1) {
            resultado = "Priority";
        } else {
            resultado = "Standard";
        }

        return resultado;
    }

    /**
     * Calcula la velocidad de carga del dock.
     *
     * @param type tipo de dock
     * @param dockIndex posición del dock
     * @param stationIndex posición de la estación
     * @return velocidad de carga
     */
    private int obtenerVelocidadDock(String type, int dockIndex,
                                     int stationIndex)
    {
        int resultado;

        if ("Solar".equals(type) || "UltraFast".equals(type)
                || "Priority".equals(type)) {
            resultado = (dockIndex + stationIndex + 1) * 20;
        } else {
            resultado = (dockIndex + 1) * 20;
        }

        return resultado;
    }

    /**
     * Crea el subtipo concreto de dock.
     *
     * @param type tipo de dock
     * @param id identificador
     * @param speed velocidad de carga
     * @param fee tarifa por Wh
     * @return dock creado
     */
    private Dock crearDock(String type, String id, int speed, float fee)
    {
        Dock resultado;

        if ("Priority".equals(type)) {
            resultado = new PriorityDock(id, speed, fee, company);
        } else if ("UltraFast".equals(type)) {
            resultado = new UltraFastDock(id, speed, fee, company);
        } else if ("Solar".equals(type)) {
            resultado = new SolarDock(id, speed, fee, company);
        } else {
            resultado = new StandardDock(id, speed, fee, company);
        }

        return resultado;
    }

    /**
     * Calcula la ruta inicial de todas las bicicletas.
     */
    private void configureRoutes()
    {
        for (ElectricBike eb : bikes) {
            eb.calculateRoute();
        }
    }

    /**
     * Muestra la información inicial.
     */
    private void showInitialInfo()
    {
        System.out.println("( Compañía " + company.getName() + " )");
        System.out.println("(-------------------)");
        System.out.println("( Electric Bikes )");
        System.out.println("(-------------------)");

        for (ElectricBike eb : bikes) {
            System.out.println(obtenerRepresentacionBicicleta(eb));
        }

        System.out.println("(-------------------)");
        System.out.println("( Bike Stations )");
        System.out.println("(-------------------)");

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
     * Muestra la información final.
     */
    private void showFinalInfo()
    {
        System.out.println("(-------------------)");
        System.out.println("( Final information )");
        System.out.println("(-------------------)");
        System.out.println("(-------------------)");
        System.out.println("( Electric Bikes )");
        System.out.println("(-------------------)");

        Collections.sort(bikes, new ComparatorEBArrivingStep());

        for (ElectricBike eb : bikes) {
            System.out.println(obtenerRepresentacionBicicleta(eb));

            for (Dock dock : eb.getRechargeHistory()) {
                System.out.println("(Dock: " + dock.getIdDock() + ")");
            }
        }

        System.out.println("(-------------------)");
        System.out.println("( Bike Stations )");
        System.out.println("(-------------------)");

        Collections.sort(stations, new ComparatorBikeStationNumerRecharged());

        for (BikeStation station : stations) {
            System.out.println(station);

            for (Dock dock : station.getDocks()) {
                System.out.println(obtenerRepresentacionDock(dock));

                for (ElectricBike eb : dock.getRechargeHistory()) {
                    System.out.println(obtenerRepresentacionBicicleta(eb));
                }
            }
        }

        showCompanyInfo();
    }

    /**
     * Muestra las notificaciones de recarga de la compañía.
     */
    private void showCompanyInfo()
    {
        System.out.println("(--------------)");
        System.out.println("( Company Info )");
        System.out.println("(--------------)");
        System.out.println("(EBCompany: Compañía " + company.getName() + ")");

        Map<Dock, List<ElectricBike>> rechargeRegister =
            company.getRechargeRegister();

        for (Map.Entry<Dock, List<ElectricBike>> entry
                : rechargeRegister.entrySet()) {

            System.out.println(obtenerRepresentacionDock(entry.getKey()));

            for (ElectricBike eb : entry.getValue()) {
                String linea = obtenerRepresentacionBicicleta(eb);
                System.out.println(linea);

                if (demo == DemoType.SIMPLE) {
                    System.out.println(linea);
                }
            }
        }
    }

    /**
     * Obtiene la representación textual de una bicicleta.
     *
     * @param eb bicicleta
     * @return representación textual
     */
    private String obtenerRepresentacionBicicleta(ElectricBike eb)
    {
        String representacion = eb.toString();

        String resultado = "(" + eb.getClass().getSimpleName()
            + representacion.substring(representacion.indexOf(':'));

        resultado = resultado.replace(" ,", ",");

        return resultado;
    }

    /**
     * Obtiene el tipo y el identificador de una bicicleta.
     *
     * @param eb bicicleta
     * @return identificación
     */
    private String obtenerIdentificacionBicicleta(ElectricBike eb)
    {
        String resultado = eb.getClass().getSimpleName()
            + ": " + eb.getIdBike();

        return resultado;
    }

    /**
     * Obtiene la representación textual de un dock.
     *
     * @param dock dock
     * @return representación textual
     */
    private String obtenerRepresentacionDock(Dock dock)
    {
        String representacion = dock.toString();

        String resultado = "(" + dock.getClass().getSimpleName()
            + representacion.substring(representacion.indexOf(':'));

        return resultado;
    }

    /**
     * Crea una demostración para el escenario solicitado usando el constructor único.
     *
     * @param escenario escenario que se va a preparar
     * @return demostración inicializada
     */
    private static EBikeDemo crearDemo(DemoType escenario)
    {
        DemoType escenarioAnterior = escenarioParaConstruir;
        EBikeDemo resultado;

        escenarioParaConstruir = escenario;

        try {
            resultado = new EBikeDemo();
        } finally {
            escenarioParaConstruir = escenarioAnterior;
        }

        return resultado;
    }

    /**
     * Punto de entrada de la aplicación.
     *
     * @param args argumentos recibidos desde la línea de comandos
     */
    public static void main(String[] args)
    {
        DemoType escenario = DEMO;
        String fileName = null;

        if (args != null && args.length > 0) {
            try {
                escenario = DemoType.valueOf(args[0].trim().toUpperCase());
            } catch (IllegalArgumentException exception) {
                fileName = args[0];
            }
        }

        if (args != null && args.length > 1) {
            fileName = args[1];
        }

        if (fileName == null) {
            EBikeDemo demo = crearDemo(escenario);
            demo.run();
        } else {
            ejecutarEnFichero(escenario, fileName);
        }
    }

    /**
     * Ejecuta la simulación y guarda la salida en un fichero UTF-8.
     *
     * @param escenario escenario que se va a simular
     * @param fileName nombre o ruta del fichero
     */
    private static void ejecutarEnFichero(DemoType escenario, String fileName)
    {
        PrintStream salidaOriginal = System.out;

        try (PrintStream salidaFichero = new PrintStream(
                new FileOutputStream(fileName), true, "UTF-8")) {

            System.setOut(salidaFichero);

            EBikeDemo demo = crearDemo(escenario);
            demo.run();

        } catch (IOException exception) {
            salidaOriginal.println("No se pudo escribir el fichero de salida: "
                + exception.getMessage());
        } finally {
            System.setOut(salidaOriginal);
        }
    }
}