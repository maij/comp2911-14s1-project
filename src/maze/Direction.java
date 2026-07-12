package maze;

/**
 * Represents the directions up, down, left and right. The x-axis increases when
 * moving to the right, and the y-axis increases when moving down.
 */
public enum Direction
{
    UP(0, -1),
    RIGHT(1, 0),
    DOWN(0, 1),
    LEFT(-1, 0);

    private int dx;
    private int dy;

    /**
     * Constructs a new Direction with the given delta x and delta y.
     * 
     * @param dx
     *            distance moved along the x-axis after moving one unit in this
     *            direction
     * @param dy
     *            distance moved along the y-axis after moving one unit in this
     *            direction
     */
    Direction(int dx, int dy)
    {
        this.dx = dx;
        this.dy = dy;
    }

    /**
     * Gets the distance moved along the x-axis after moving one unit in this
     * direction.
     * 
     * @return the distance moved along the x-axis after moving one unit in this
     *         direction
     */
    public int getDeltaX()
    {
        return this.dx;
    }

    /**
     * Gets the distance moved along the y-axis after moving one unit in this
     * direction.
     * 
     * @return the distance moved along the y-axis after moving one unit in this
     *         direction
     */
    public int getDeltaY()
    {
        return this.dy;
    }

    /**
     * Gets the Direction with the delta x and delta y of this Direction
     * negated.
     * 
     * @return the Direction with the delta x and delta y of this Direction
     *         negated
     */
    public Direction getOpposite()
    {
        if (this == UP)
        {
            return DOWN;
        }
        else if (this == DOWN)
        {
            return UP;
        }
        else if (this == LEFT)
        {
            return RIGHT;
        }
        else if (this == RIGHT)
        {
            return LEFT;
        }
        else
        {
            return null;
        }
    }
}
