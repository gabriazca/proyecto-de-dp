/**
 * Modela una ubicación en una ciudad formada por una cuadrícula
 * bidimensional mediante coordenadas (x, y).
 * @author Gabriel Marcos de Azcárate y Carlos de la Osa García
 * @author Clases DP
 * @version 2026.10.13
 */
public class Location
{
    // ==================================================
    // ATRIBUTOS
    // ==================================================

    /**
     * Coordenada horizontal de la ubicación.
     */
    private int x;

    /**
     * Coordenada vertical de la ubicación.
     */
    private int y;

    // ==================================================
    // CONSTRUCTOR
    // ==================================================

    /**
     * Modela una ubicación en la ciudad.
     * @param x Coordenada x. Debe ser no negativa.
     * @param y Coordenada y. Debe ser no negativa.
     * @throws IllegalArgumentException Si una coordenada es negativa.
     */
    public Location(int x, int y)
    {
        // Se comprueba que las coordenadas no sean negativas.
        if (x < 0) {
            throw new IllegalArgumentException(
                "Coordenada x negativa: " + x);
        }

        if (y < 0) {
            throw new IllegalArgumentException(
                "Coordenada y negativa: " + y);
        }

        this.x = x;
        this.y = y;
    }

    // ==================================================
    // GETTERS
    // ==================================================

    /**
     * Obtiene la coordenada horizontal de la ubicación.
     *
     * @return coordenada x
     */
    public int getX()
    {
        // Se devuelve la coordenada horizontal.
        return x;
    }

    /**
     * Obtiene la coordenada vertical de la ubicación.
     *
     * @return coordenada y
     */
    public int getY()
    {
        // Se devuelve la coordenada vertical.
        return y;
    }

    // ==================================================
    // MÉTODOS
    // ==================================================

    /**
     * Genera la siguiente ubicación a visitar en línea recta
     * hacia el destino.
     * @param destino La ubicación a la que queremos llegar.
     * @return La siguiente ubicación, un paso más cerca del destino.
     * Devuelve el destino si ya estamos en él.
     * @throws NullPointerException Si la localización de destino es null.
     */
    public Location siguienteUbicacion(Location destino)
    {
        // Se comprueba que el destino sea válido.
        if (destino == null) {
            throw new NullPointerException(
                "La localización de destino no puede ser null");
        }

        int nuevaX, nuevaY;

        // Avanzamos, retrocedemos o permanecemos en el mismo eje X.
        if (this.x == destino.x) {
            nuevaX = this.x;
        } else if (this.x < destino.x) {
            nuevaX = this.x + 1;
        } else {
            nuevaX = this.x - 1;
        }

        // Avanzamos, retrocedemos o permanecemos en el mismo eje Y.
        if (this.y == destino.y) {
            nuevaY = this.y;
        } else if (this.y < destino.y) {
            nuevaY = this.y + 1;
        } else {
            nuevaY = this.y - 1;
        }

        // Se crea una nueva ubicación con las coordenadas calculadas.
        Location location = new Location(nuevaX, nuevaY);

        return location;
    }

    /**
     * Obtiene la siguiente posición hacia el destino.
     * Alias en inglés del método {@link #siguienteUbicacion(Location)}.
     *
     * @param destination posición de destino
     * @return nueva posición situada un paso más cerca del destino
     * @throws NullPointerException si destination es null
     */
    public Location nextLocation(Location destination)
    {
        return siguienteUbicacion(destination);
    }

    /**
     * Determina el número de movimientos necesarios para llegar
     * desde esta ubicación hasta el destino, utilizando la
     * distancia de Chebyshev.
     * (El máximo de las diferencias absolutas de las coordenadas).
     * @param destino La ubicación de destino.
     * @return El número de pasos necesarios.
     * @throws NullPointerException Si la localización de destino es null.
     */
    public int distancia(Location destino)
    {
        // Se comprueba que el destino no sea nulo.
        if (destino == null) {
            throw new NullPointerException(
                "La localización de destino no puede ser null");
        }

        int distancia;

        // Se calculan las diferencias entre las coordenadas.
        int diferenciaX = destino.x - this.x;
        int diferenciaY = destino.y - this.y;

        // Si alguna diferencia es negativa, se convierte en positiva.
        if (diferenciaX < 0) {
            diferenciaX = diferenciaX * -1;
        }

        if (diferenciaY < 0) {
            diferenciaY = diferenciaY * -1;
        }

        // La distancia de Chebyshev utiliza la diferencia mayor.
        if (diferenciaX < diferenciaY) {
            distancia = diferenciaY;
        } else if (diferenciaX > diferenciaY) {
            distancia = diferenciaX;
        } else {
            distancia = diferenciaX;
        }

        return distancia;
    }

    /**
     * Calcula la distancia de Chebyshev hasta otra posición.
     * Alias en inglés del método {@link #distancia(Location)}.
     *
     * @param destination posición de destino
     * @return máximo entre las diferencias absolutas de las coordenadas
     * @throws NullPointerException si destination es null
     */
    public int distance(Location destination)
    {
        return distancia(destination);
    }

    // ==================================================
    // EQUALS Y HASHCODE
    // ==================================================

    /**
     * Implementa la igualdad entre ubicaciones.
     * @param otro El objeto con el que se compara.
     * @return true si el otro objeto es una ubicación y tiene
     * las mismas coordenadas x e y; false en caso contrario.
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
        } else if (!(otro instanceof Location)) {
            resultado = false;
        } else {
            // Se convierte el objeto para acceder a sus coordenadas.
            Location otra = (Location) otro;

            // Se comprueba que ambas coordenadas coincidan.
            resultado = this.x == otra.x && this.y == otra.y;
        }

        return resultado;
    }

    /**
     * Genera un código hash para la ubicación.
     * Utiliza los 16 bits superiores para el valor de y
     * y los 16 bits inferiores para el valor de x.
     *
     * @return El código hash de la ubicación.
     */
    @Override
    public int hashCode()
    {
        // Se combinan ambas coordenadas en un único valor entero.
        return (y << 16) + x;
    }

    // ==================================================
    // TOSTRING
    // ==================================================

    /**
     * @return Una representación de la ubicación con el formato "x-y".
     */
    @Override
    public String toString()
    {
        // Se conserva el formato de coordenadas utilizado en la salida.
        return getX() + "-" + getY();
    }
}