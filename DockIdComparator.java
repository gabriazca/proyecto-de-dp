
import java.util.Comparator;

/**
 * Compara dos docks según su identificador,
 * en orden creciente.
 *
 * @author
 * @version
 */
public class DockIdComparator implements Comparator<Dock>
{
    /**
     * Compara los identificadores de dos docks.
     *
     * @param dock1 primer dock
     * @param dock2 segundo dock
     * @return resultado de la comparación
     */
    @Override
    public int compare(Dock dock1, Dock dock2)
    {
        return dock1.getIdDock().compareTo(dock2.getIdDock());
    }
}
