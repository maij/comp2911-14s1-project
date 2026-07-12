package maze;

/**
 * Treasure that can be collected in a maze to increase the score of players.
 */
public class Treasure implements Item
{
    private static final long serialVersionUID = 1L;

    private int value;

    /**
     * Constructs Treasure with the given value.
     * 
     * @param value
     *            the value of this Treasure
     */
    public Treasure(int value)
    {
        this.value = value;
    }

    /**
     * Gets the value of this Treasure. Treasure with a higher value is more
     * valuable.
     * 
     * @return the value of this Treasure
     */
    public int getValue()
    {
        return this.value;
    }
}
