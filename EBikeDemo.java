import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.*;
/**
 * Proporciona un entorno de demostración y simulación de bicicletas
 * eléctricas y estaciones de recarga.
 * Permite crear los elementos de la simulación, ejecutar los turnos
 * y mostrar la información inicial y final.
 *
 * @author DP Classes
 * @version 2026
 */
public class EBikeDemo
{
    // Tamaño máximo del mapa en el eje horizontal (X).
    public static final int MAXX = 20;

    // Tamaño máximo del mapa en el eje vertical (Y).
    public static final int MAXY = 20;

    // Número máximo de turnos que se ejecutarán en la simulación.
    public static final int MAXSTEPS = 50;

    // Empresa encargada de gestionar las bicicletas y las estaciones.
    private EBCompany company;

    // Lista que almacena todas las bicicletas eléctricas de la simulación.
    private List<ElectricBike> bikes;

    // Lista que almacena todas las estaciones de bicicletas de la simulación.
    private List<BikeStation> stations;

    // Tipo de demostración que determina los elementos que se crearán.
    private static final DemoType DEMO = DemoType.SIMPLE;

    /**
     * Construye el entorno de demostración.
     * Inicializa la empresa y las listas de bicicletas y estaciones.
     * Finalmente, prepara la simulación mediante el método reset().
     */
    public EBikeDemo()
    {
        company = new EBCompany("EBBike Cáceres");
        bikes = new ArrayList<ElectricBike>();
        stations = new ArrayList<BikeStation>();
        reset();
    }

    /**
     * Ejecuta la simulación durante el número máximo de turnos establecido.
     * En cada turno, todas las bicicletas realizan su acción correspondiente.
     * Al finalizar, muestra la información final de la simulación.
     */
    public void run()
    {
        for (int step = 0; step < MAXSTEPS; step++) {
            step(step);
        }

        showFinalInfo();
    }

    /**
     * Ejecuta un turno de la simulación para todas las bicicletas.
     * Comprueba si cada bicicleta ha realizado una recarga o ha llegado
     * a su destino y muestra su estado actualizado.
     *
     * @param step Número del turno actual de la simulación.
     */
    public void step(int step)
    {
        for (ElectricBike eb : bikes) {
            // Guardamos los datos de la bicicleta antes de realizar su acción.
            int recargasAntes = eb.getChargesCount();
            int whAntes = eb.getWsCharged();
            float costeAntes = eb.getChargestCost();

            // La bicicleta realiza su acción durante el turno actual.
            eb.act(step);

            // Comprobamos si la bicicleta ha realizado una nueva recarga.
            if (eb.getChargesCount() > recargasAntes) {
                Dock dock = getLastDock(eb);

                // Calculamos la energía cargada y el coste de esta recarga.
                int whCargados = eb.getWsCharged() - whAntes;
                float coste = eb.getChargestCost() - costeAntes;

                // Mostramos los datos de la recarga realizada.
                System.out.println("(step: " + step + " - ElectricBike: "
                    + eb.getIdBike() + " recharges: " + whCargados
                    + "wh at dock: " + dock.getIdDock()
                    + " with cost: " + coste + "€ ********)");
            }

            // Comprobamos si la bicicleta acaba de llegar a su destino final.
            if (eb.getArrivingStep() == step) {
                System.out.println("(step: " + step + " - ElectricBike: "
                    + eb.getIdBike() + " at target destination ********)");
            }

            // Mostramos el estado actualizado de la bicicleta después de actuar.
            System.out.println("(step: " + step + " - " + eb.toString().substring(1));
        }
    }

    /**
     * Obtiene el último dock utilizado por una bicicleta para recargar.
     *
     * @param eb Bicicleta de la que se quiere obtener el último dock utilizado.
     * @return Último dock utilizado por la bicicleta o null si no ha recargado.
     */
    private Dock getLastDock(ElectricBike eb)
    {
        Dock ultimo = null;

        // Recorremos los docks utilizados y guardamos el último de la colección.
        for (Dock dock : eb.getDocks()) {
            ultimo = dock;
        }

        return ultimo;
    }

    /**
     * Reinicia la simulación y prepara de nuevo todos sus elementos.
     * Limpia las listas, reinicia la empresa, crea las bicicletas,
     * las estaciones y los docks, y configura las rutas iniciales.
     * Finalmente, muestra la información de partida.
     */
    public void reset()
    {
        // Vaciamos las listas para eliminar los elementos anteriores.
        bikes.clear();
        stations.clear();

        // Reiniciamos los datos almacenados en la empresa.
        company.reset();

        // Creamos las bicicletas, las estaciones y sus correspondientes docks.
        createElectricBikes();
        createStations();
        createDocks();

        // Calculamos las rutas iniciales de todas las bicicletas.
        configureRoutes();

        // Mostramos los datos iniciales de la simulación.
        showInitialInfo();
    }

    /**
     * Crea las bicicletas eléctricas que participarán en la simulación.
     * Establece sus posiciones iniciales, destinos, identificadores
     * y capacidades de batería según el tipo de demostración seleccionado.
     */
    private void createElectricBikes()
    {
        // Coordenadas de las posiciones iniciales de las bicicletas.
        Location[] locations = {
            new Location(10,13), new Location(8,4),
            new Location(8,4), new Location(15,10),
            new Location(1,1), new Location(2,2),
            new Location(11,13), new Location(14,16)
        };

        // Coordenadas de los destinos finales de las bicicletas.
        Location[] targetLocations = {
            new Location(1,1), new Location(19,19),
            new Location(12,17), new Location(4,4),
            new Location(1,10), new Location(5,5),
            new Location(8,7), new Location(19,19)
        };

        // Creamos el número de bicicletas establecido para la demostración.
        for (int i = 0; i < DEMO.getNumBikesToCreate(); i++) {
            ElectricBike eb = new ElectricBike(
                company, locations[i], targetLocations[i],
                "EBCC" + i, (i + 1) * 15
            );

            // Registramos cada bicicleta en la empresa y en la lista.
            company.addElectricBike(eb);
            bikes.add(eb);
        }

        // Ordenamos las bicicletas según su identificador.
        bikes.sort(new ComparatorEBPlate());
    }

    /**
     * Crea las estaciones de bicicletas y establece sus ubicaciones
     * en el mapa según el escenario de demostración seleccionado.
     */
    private void createStations()
    {
        // Coordenadas de las ubicaciones de las estaciones.
        Location[] locations = {
            new Location(10,5), new Location(10,11),
            new Location(14,16), new Location(8,4)
        };

        // Creamos el número de estaciones establecido para la demostración.
        for (int i = 0; i < DEMO.getNumStationsToCreate(); i++) {
            BikeStation bs = new BikeStation("CC0" + i, locations[i]);

            // Registramos cada estación en la empresa y en la lista.
            company.addBikeStation(bs);
            stations.add(bs);
        }

        // Ordenamos las estaciones según su identificador.
        stations.sort(new ComparatorBikeStationId());
    }

    /**
     * Crea los docks correspondientes a cada estación.
     * Asigna a cada dock un identificador, una velocidad de carga
     * y una tarifa de recarga.
     */
    private void createDocks()
    {
        // Recorremos todas las estaciones creadas.
        for (BikeStation station : stations) {

            // Creamos el número de docks establecido para cada estación.
            for (int i = 0; i < DEMO.getNumDocksToCreate(); i++) {
                Dock d = new Dock(
                    station.getIdentificador() + "_00" + i,
                    (i + 1) * 20,
                    (i + 1) * 0.20f
                );

                // Añadimos el dock a la estación correspondiente.
                station.anadirDock(d);
            }
        }
    }

    /**
     * Calcula y configura la ruta inicial de cada bicicleta.
     * Cada bicicleta determina si puede llegar directamente a su destino
     * o si necesita realizar una parada en una estación de recarga.
     */
    private void configureRoutes()
    {
        // Recorremos todas las bicicletas y calculamos sus rutas.
        for (ElectricBike eb : bikes) {
            eb.calculateRoute();
        }
    }

    /**
     * Muestra la información inicial de la simulación.
     * Presenta los datos de la empresa, las bicicletas, las estaciones
     * y los docks antes de comenzar la ejecución.
     */
    private void showInitialInfo()
    {
        // Mostramos el nombre de la empresa.
        System.out.println("( Compañía " + company.getName() + " )");

        System.out.println("(-------------------)");
        System.out.println("( Electric Bikes )");
        System.out.println("(-------------------)");

        // Mostramos la información inicial de todas las bicicletas.
        for (ElectricBike eb : bikes) {
            System.out.println(eb);
        }

        System.out.println("(-------------------)");
        System.out.println("( Bike Stations )");
        System.out.println("(-------------------)");

        // Mostramos cada estación y los docks que tiene asociados.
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
     * Muestra la información final de la simulación.
     * Presenta las bicicletas ordenadas por su turno de llegada y los docks
     * utilizados por cada una. También muestra las estaciones ordenadas
     * según el número de bicicletas recargadas y la información de sus docks.
     */
    private void showFinalInfo()
    {
        System.out.println("(-------------------)");
        System.out.println("( Final information )");
        System.out.println("(-------------------)");

        System.out.println("(-------------------)");
        System.out.println("( Electric Bikes )");
        System.out.println("(-------------------)");

        // Ordenamos las bicicletas según su turno de llegada al destino.
        bikes.sort(new ComparatorEBArrivingStep());

        // Mostramos cada bicicleta y los docks en los que ha recargado.
        for (ElectricBike eb : bikes) {
            System.out.println(eb);

            // Mostramos los docks utilizados por la bicicleta.
            for (Dock dock : eb.getDocks()) {
                System.out.println("(Dock: " + dock.getIdDock() + ")");
            }
        }

        System.out.println("(-------------------)");
        System.out.println("( Bike Stations )");
        System.out.println("(-------------------)");

        // Ordenamos las estaciones según el número de bicicletas recargadas.
        stations.sort(new ComparatorBikeStationNumerRecharged());

        // Mostramos las estaciones y la información de sus docks.
        for (BikeStation station : stations) {
            System.out.println(station);

            for (Dock dock : station.getDocks()) {
                System.out.println(dock);

                // Mostramos las bicicletas que han recargado en cada dock.
                for (ElectricBike eb : dock.getBikesRecharged()) {
                    System.out.println(eb);
                }
            }
        }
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