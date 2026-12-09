
/**
 * Write a description of class PremiumEB here.
 * 
 * @author (your name) 
 * @version (a version number or a date)
 */
public class PremiumEB extends ElectricBike
{
    // instance variables - replace the example below with your own
    private int x;

    /**
     * Constructor for objects of class PremiumEB
     */
    public PremiumEB(EBCompany company, Location location,
                        Location targetLocation, String id, int batteryCapacity)
    {
      super(company,location,targetLocation,id,batteryCapacity)  ;     
    }

    /**
     * An example of a method - replace this comment with your own
     * 
     * @param  y   a sample parameter for a method
     * @return     the sum of x and y 
     */
    public int sampleMethod(int y)
    {
        // put your code here
        return x + y;
    }
}