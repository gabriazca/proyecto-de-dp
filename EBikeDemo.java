
import java.util.*;

/**
 * Proporciona un entorno de demostración y simulación para bicicletas
 * eléctricas y estaciones de bicicletas.
 *
 * @author DP Clasess
 * @version 2026
 */
public class EBikeDemo
{
    public static final int MAXX = 20;
    public static final int MAXY = 20;
    public static final int MAXSTEPS = 50;

    private EBCompany company;
    private List<ElectricBike> bikes;
    private List<BikeStation> stations;

    private static final DemoType DEMO = DemoType.SIMPLE;

    /**
     * Constructor de EBikeDemo.
     * Inicializa la empresa y las listas y prepara la simulación.
     */
    public EBikeDemo()
    {
        company = new EBCompany("EBBike Cáceres");
        bikes = new ArrayList<ElectricBike>();
        stations = new ArrayList<BikeStation>();
        reset();
    }

    /**
     * Ejecuta la simulación durante 50 pasos y muestra el resultado final.
     */
    public void run()
    {
        for (int step = 0; step < MAXSTEPS; step++) {
            step(step);
        }

        showFinalInfo();
    }

    /**
     * Ejecuta un paso de la simulación para todas las bicicletas.
     * @param step Número del paso actual.
     */
    public void step(int step)
    {
        for (ElectricBike eb : bikes) {
            int recargasAntes = eb.getChargesCount();
            int whAntes = eb.getWsCharged();
            float costeAntes = eb.getChargestCost();

            eb.act(step);

            // Si la bicicleta ha realizado una recarga.
            if (eb.getChargesCount() > recargasAntes) {
                Dock dock = getLastDock(eb);

                int whCargados = eb.getWsCharged() - whAntes;
                float coste = eb.getChargestCost() - costeAntes;

                System.out.println("(step: " + step + " - ElectricBike: "
                    + eb.getIdBike() + " recharges: " + whCargados
                    + "wh at dock: " + dock.getIdDock()
                    + " with cost: " + coste + "€ ********)");
            }

            // Si la bicicleta acaba de llegar a su destino.
            if (eb.getArrivingStep() == step) {
                System.out.println("(step: " + step + " - ElectricBike: "
                    + eb.getIdBike() + " at target destination ********)");
            }

            // Mostramos el estado de la bicicleta después de actuar.
            System.out.println("(step: " + step + " - " + eb.toString().substring(1));
        }
    }

    /**
     * Devuelve el último dock utilizado por una bicicleta.
     * @param eb Bicicleta cuyo último dock queremos obtener.
     * @return Último dock utilizado o null si no ha recargado.
     */
    private Dock getLastDock(ElectricBike eb)
    {
        Dock ultimo = null;

        for (Dock dock : eb.getDocks()) {
            ultimo = dock;
        }

        return ultimo;
    }

    /**
     * Reinicia la simulación y crea de nuevo todos sus elementos.
     */
    public void reset()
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
     * Crea las bicicletas eléctricas iniciales.
     */
    private void createElectricBikes()
    {
        Location[] locations = {
            new Location(10,13), new Location(8,4),
            new Location(8,4), new Location(15,10),
            new Location(1,1), new Location(2,2),
            new Location(11,13), new Location(14,16)
        };

        Location[] targetLocations = {
            new Location(1,1), new Location(19,19),
            new Location(12,17), new Location(4,4),
            new Location(1,10), new Location(5,5),
            new Location(8,7), new Location(19,19)
        };

        for (int i = 0; i < DEMO.getNumBikesToCreate(); i++) {
            ElectricBike eb = new ElectricBike(
                company, locations[i], targetLocations[i],
                "EBCC" + i, (i + 1) * 15
            );

            company.addElectricBike(eb);
            bikes.add(eb);
        }

        bikes.sort(new ComparatorEBPlate());
    }

    /**
     * Crea las estaciones de bicicletas iniciales.
     */
    private void createStations()
    {
        Location[] locations = {
            new Location(10,5), new Location(10,11),
            new Location(14,16), new Location(8,4)
        };

        for (int i = 0; i < DEMO.getNumStationsToCreate(); i++) {
            BikeStation bs = new BikeStation("CC0" + i, locations[i]);

            company.addBikeStation(bs);
            stations.add(bs);
        }

        stations.sort(new ComparatorBikeStationId());
    }

    /**
     * Crea los docks de cada estación.
     */
    private void createDocks()
    {
        for (BikeStation station : stations) {
            for (int i = 0; i < DEMO.getNumDocksToCreate(); i++) {
                Dock d = new Dock(
                    station.getIdentificador() + "_00" + i,
                    (i + 1) * 20,
                    (i + 1) * 0.20f
                );

                station.anadirDock(d);
            }
        }
    }

    /**
     * Calcula la ruta inicial de cada bicicleta.
     */
    private void configureRoutes()
    {
        for (ElectricBike eb : bikes) {
            eb.calculateRoute();
        }
    }

    /**
     * Muestra la información inicial de la simulación.
     */
    private void showInitialInfo()
    {
        System.out.println("( Compañía " + company.getName() + " )");

        System.out.println("(-------------------)");
        System.out.println("( Electric Bikes )");
        System.out.println("(-------------------)");

        for (ElectricBike eb : bikes) {
            System.out.println(eb);
        }

        System.out.println("(-------------------)");
        System.out.println("( Bike Stations )");
        System.out.println("(-------------------)");

        for (BikeStation station : stations) {
            System.out.println(station);

            for (Dock dock : station.getDocks()) {
                System.out.println(dock);
            }
        }

        System.out.println("(------------------)");
        System.out.println("( Simulation start )");
        System.out.println("(------------------)");
    }

    /**
     * Muestra la información final de bicicletas, estaciones y docks.
     */
    private void showFinalInfo()
    {
        System.out.println("(-------------------)");
        System.out.println("( Final information )");
        System.out.println("(-------------------)");

        System.out.println("(-------------------)");
        System.out.println("( Electric Bikes )");
        System.out.println("(-------------------)");

        bikes.sort(new ComparatorEBArrivingStep());

        for (ElectricBike eb : bikes) {
            System.out.println(eb);

            // Mostramos los docks en los que ha recargado.
            for (Dock dock : eb.getDocks()) {
                System.out.println("(Dock: " + dock.getIdDock() + ")");
            }
        }

        System.out.println("(-------------------)");
        System.out.println("( Bike Stations )");
        System.out.println("(-------------------)");

        stations.sort(new ComparatorBikeStationNumerRecharged());

        for (BikeStation station : stations) {
            System.out.println(station);

            for (Dock dock : station.getDocks()) {
                System.out.println(dock);

                // Mostramos las bicicletas recargadas en cada dock.
                for (ElectricBike eb : dock.getBikesRecharged()) {
                    System.out.println(eb);
                }
            }
        }
    }

    /**
     * Método principal de ejecución.
     */
    public static void main()
    {
        EBikeDemo demo = new EBikeDemo();
        demo.run();
    }
}
