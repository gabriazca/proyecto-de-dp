
import java.util.Comparator;

/**
 * Compara dos docks según su identificador,
 * en orden creciente.
 *
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @version 2026
 */
public class DockIdComparator implements Comparator<Dock>
{
    /**
     * Construye comparador de docks por identificador.
     */
    public DockIdComparator() {
        // No requiere inicialización adicional.
    }

    /**
     * Compara los identificadores de dos docks.
     *
     * @param dock1 primer dock
     * @param dock2 segundo dock
     * @return resultado negativo, cero o positivo según
     *         el orden de los identificadores
     */
    @Override
    public int compare(Dock dock1, Dock dock2)
    {
        // Se comparan los identificadores de ambos docks.
        int resultado = dock1.getIdDock().compareTo(dock2.getIdDock());

        return resultado;
    }
}
