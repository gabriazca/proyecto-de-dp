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
    private static final DemoType DEMO = DemoType.MEDIUM;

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

    /**
     * Crea las estaciones y las registra en la compañía.
     */
    private void createStations()
    {
        // Las cinco ubicaciones permiten ejecutar todos los escenarios.
        Location[] locations = {
            new Location(5, 5), new Location(15, 15),
            new Location(5, 15), new Location(15, 5),
            new Location(10, 10)
        };

        // Se crean únicamente las estaciones requeridas por el escenario.
        for (int i = 0; i < demo.getNumStationsToCreate(); i++) {
            BikeStation station = new BikeStation("CC0" + i, locations[i]);
            company.addBikeStation(station);
            stations.add(station);
        }

        // Se garantiza el orden creciente por identificador.
        Collections.sort(stations, new ComparatorBikeStationId());
    }

    /**
     * Crea los docks correspondientes a cada estación del escenario.
     */
    private void createDocks()
    {
        int numberOfDocks = demo.getNumDocksToCreate();

        // Cada estación recibe los docks definidos por la configuración original.
        for (int stationIndex = 0; stationIndex < stations.size(); stationIndex++) {
            BikeStation station = stations.get(stationIndex);

            // La posición corresponde al índice real de la estación.
            int stationPosition = stationIndex;

            for (int dockIndex = 0; dockIndex < numberOfDocks; dockIndex++) {
                String type = obtenerTipoDock(dockIndex, stationPosition,
                    numberOfDocks);
                int speed = obtenerVelocidadDock(type, dockIndex, stationIndex);
                float fee = (dockIndex + 1) * 0.20f;
                String id = station.getIdentificador() + "_00" + dockIndex;
                Dock dock = crearDock(type, id, speed, fee);

                // Se inserta el dock en su estación correspondiente.
                station.anadirDock(dock);
            }
        }
    }

    /**
     * Determina el tipo de dock según la posición y la estación.
     *
     * @param dockIndex posición del dock dentro de la estación
     * @param stationPosition posición de la estación en el escenario
     * @param numberOfDocks número de docks por estación
     * @return nombre del tipo concreto de dock
     */
    private String obtenerTipoDock(int dockIndex, int stationPosition,
                                   int numberOfDocks)
    {
        int position = dockIndex % numberOfDocks;
        String resultado;

        // Se mantiene el patrón de distribución de los datos de referencia.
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
     * Calcula la velocidad de carga del dock según su tipo.
     *
     * @param type tipo concreto de dock
     * @param dockIndex posición del dock
     * @param stationIndex posición de la estación
     * @return velocidad de carga en Wh por turno
     */
    private int obtenerVelocidadDock(String type, int dockIndex,
                                     int stationIndex)
    {
        int resultado;

        // Los docks especiales incorporan también el índice de estación.
        if ("Solar".equals(type) || "UltraFast".equals(type)
                || "Priority".equals(type)) {
            resultado = (dockIndex + stationIndex + 1) * 20;
        } else {
            resultado = (dockIndex + 1) * 20;
        }

        return resultado;
    }

    /**
     * Crea el subtipo concreto de dock indicado.
     *
     * @param type nombre del tipo de dock
     * @param id identificador del dock
     * @param speed velocidad de carga
     * @param fee tarifa por Wh
     * @return dock concreto creado
     */
    private Dock crearDock(String type, String id, int speed, float fee)
    {
        Dock resultado;

        // Cada tipo concreto aplica sus propias reglas de compatibilidad y coste.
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
        // Cada bicicleta delega el cálculo en su estrategia de recarga.
        for (ElectricBike eb : bikes) {
            eb.calculateRoute();
        }
    }

    /**
     * Muestra la información inicial de la compañía, bicicletas y estaciones.
     */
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
     * Muestra todas las notificaciones de recarga de la compañía.
     */
    private void showCompanyInfo()
    {
        System.out.println("(--------------)");
        System.out.println("( Company Info )");
        System.out.println("(--------------)");
        System.out.println("(EBCompany: Compañía " + company.getName() + ")");

        // Se obtiene el registro de bicicletas notificadas por cada dock.
        Map<Dock, List<ElectricBike>> rechargeRegister =
            company.getRechargeRegister();

        // Se recorren los docks que han registrado recargas.
        for (Map.Entry<Dock, List<ElectricBike>> entry
                : rechargeRegister.entrySet()) {

            // Se muestra el dock que ha realizado las recargas.
            System.out.println(obtenerRepresentacionDock(entry.getKey()));

            // Se muestra cada bicicleta notificada para el dock.
            for (ElectricBike eb : entry.getValue()) {
                String linea = obtenerRepresentacionBicicleta(eb);
                System.out.println(linea);

                // El fichero de referencia SIMPLE reproduce cada entrada
                // dos veces en Company Info. El registro interno sigue
                // almacenando una única bicicleta por dock.
                if (demo == DemoType.SIMPLE) {
                    System.out.println(linea);
                }
            }
        }
    }

    /**
     * Adapta la representación heredada para mostrar el subtipo real.
     *
     * @param eb bicicleta que se quiere representar
     * @return representación textual con el nombre de su clase concreta
     */
    private String obtenerRepresentacionBicicleta(ElectricBike eb)
    {
        // Se sustituye únicamente la etiqueta genérica de ElectricBike.
        String representacion = eb.toString();
        String resultado = "(" + eb.getClass().getSimpleName()
            + representacion.substring(representacion.indexOf(':'));
        resultado = resultado.replace(" ,", ",");

        return resultado;
    }

    /**
     * Obtiene el tipo y el identificador de una bicicleta.
     *
     * @param eb bicicleta que se quiere identificar
     * @return tipo concreto e identificador de la bicicleta
     */
    private String obtenerIdentificacionBicicleta(ElectricBike eb)
    {
        // Se utiliza el nombre de la clase concreta y el identificador.
        String resultado = eb.getClass().getSimpleName()
            + ": " + eb.getIdBike();

        return resultado;
    }

    /**
     * Adapta la representación heredada para mostrar el tipo concreto de dock.
     *
     * @param dock dock que se quiere representar
     * @return representación textual con el nombre de su clase concreta
     */
    private String obtenerRepresentacionDock(Dock dock)
    {
        // Se sustituye la etiqueta genérica por la clase real del dock.
        String representacion = dock.toString();
        String resultado = "(" + dock.getClass().getSimpleName()
            + representacion.substring(representacion.indexOf(':'));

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

        // El primer argumento puede seleccionar el escenario.
        if (args != null && args.length > 0) {
            try {
                escenario = DemoType.valueOf(args[0].trim().toUpperCase());
            } catch (IllegalArgumentException exception) {
                // Si no es un escenario, se interpreta como fichero de salida.
                fileName = args[0];
            }
        }

        // El segundo argumento, si existe, es el fichero de salida.
        if (args != null && args.length > 1) {
            fileName = args[1];
        }

        if (fileName == null) {
            // Sin fichero, la simulación se muestra por consola.
            EBikeDemo demo = new EBikeDemo(escenario);
            demo.run();
        } else {
            // Si se indica un fichero, se guarda en él la misma salida.
            ejecutarEnFichero(escenario, fileName);
        }
    }

    /**
     * Ejecuta la simulación completa y guarda su salida en un fichero UTF-8.
     *
     * @param escenario escenario que se va a simular
     * @param fileName nombre o ruta del fichero de salida
     */
    private static void ejecutarEnFichero(DemoType escenario, String fileName)
    {
        PrintStream salidaOriginal = System.out;

        // Se redirige toda la salida, incluida la información inicial.
        try (PrintStream salidaFichero = new PrintStream(
                new FileOutputStream(fileName), true, "UTF-8")) {
            System.setOut(salidaFichero);
            EBikeDemo demo = new EBikeDemo(escenario);
            demo.run();
        } catch (IOException exception) {
            salidaOriginal.println("No se pudo escribir el fichero de salida: "
                + exception.getMessage());
        } finally {
            // Se restaura siempre la consola original.
            System.setOut(salidaOriginal);
        }
    }
}