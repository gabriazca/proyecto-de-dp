
import java.util.Set;
import java.util.LinkedHashSet;

/**
 * Modela una unidad de carga dentro de una BikeStation.
 * Registra sus capacidades de carga, su tarifa y las bicicletas
 * eléctricas que ha recargado.
 */
public class Dock
{
    private String idDock;
    private int chargingSpeed;
    private float chargingFee;
    private Set<ElectricBike> bikesRecharged;
    private float amountCollected;
    private boolean free;

    /**
     * Constructor de objetos de la clase Dock.
     * @param id Identificador del dock.
     * @param speed Velocidad de carga.
     * @param fee Tarifa de carga.
     */
    public Dock(String id, int speed, float fee)
    {
        if (id == null || id.length() != 8) {
            throw new IllegalArgumentException(
                "Identificador introducido no válido: " + id);
        }

        if (speed < 0) {
            throw new IllegalArgumentException(
                "Velocidad no válida y negativa: " + speed);
        }

        if (fee < 0) {
            throw new IllegalArgumentException(
                "Tarifa no válida y negativa: " + fee);
        }

        idDock = id;
        chargingSpeed = speed;
        chargingFee = fee;
        bikesRecharged = new LinkedHashSet<>();
        amountCollected = 0;
        free = true;
    }

    public String getIdDock()
    {
        return idDock;
    }

    public int getChargingSpeed()
    {
        return chargingSpeed;
    }

    public float getChargingFee()
    {
        return chargingFee;
    }

    public boolean isFree()
    {
        return free;
    }
    public Set<ElectricBike> getBikesRecharged()
{
    return bikesRecharged;
}
    public int getNumerEVRecharged()
    {
        int recargas = bikesRecharged.size();
        return recargas;
    }

    public void addElectricBike(ElectricBike eb)
    {
        if (eb != null) {
            bikesRecharged.add(eb);
        }
    }

    public void updateCollectedAmount(float amount)
    {
        amountCollected = amountCollected + amount;
    }

    /**
     * Ocupa el dock cuando una bicicleta realiza una recarga.
     */
    public void occupy()
    {
        free = false;
    }

    /**
     * Libera el dock para que pueda utilizarlo otra bicicleta.
     */
    public void release()
    {
        free = true;
    }

    public float recharge(ElectricBike eb, int wh)
    {
        float coste = wh * chargingFee;

        updateCollectedAmount(coste);
        addElectricBike(eb);
        occupy();

        return coste;
    }

    @Override
    public boolean equals(Object otro)
    {
        boolean resultado;

        if (this == otro) {
            resultado = true;
        } else if (otro == null) {
            resultado = false;
        } else if (!(otro instanceof Dock)) {
            resultado = false;
        } else {
            Dock otroDock = (Dock) otro;
            resultado = this.idDock.equals(otroDock.idDock);
        }

        return resultado;
    }

    @Override
    public int hashCode()
    {
        return idDock.hashCode();
    }

    @Override
    public String toString()
    {
        return "(Dock: " + getIdDock() + ", "
            + getChargingSpeed() + "wh, "
            + getChargingFee() + "€, "
            + getNumerEVRecharged() + ", "
            + amountCollected + "€)";
    }
}
