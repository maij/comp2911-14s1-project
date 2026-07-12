package maze;

import java.io.Serializable;

/**
 * Represents a point in the Cartesian plane.
 * 
 * This class is immutable.
 */
public class Point implements Serializable
{
    private static final long serialVersionUID = 1L;

    private int x;
    private int y;

    /**
     * Constructs a Point with the given coordinates.
     * 
     * @param x
     *            The x coordinate of this Point
     * @param y
     *            The x coordinate of this Point
     */
    public Point(int x, int y)
    {
        this.x = x;
        this.y = y;
    }

    /**
     * Gets the x coordinate of this Point.
     * 
     * @return the x coordinate of this Point
     */
    public int getX()
    {
        return x;
    }

    /**
     * Gets the y coordinate of this Point.
     * 
     * @return the y coordinate of this Point
     */
    public int getY()
    {
        return y;
    }

    /**
     * Creates a Point representing this Point plus 1 unit in the given
     * Direction.
     * 
     * @param direction
     *            the Direction of the new Point from this Point
     */
    public Point add(Direction direction)
    {
        int newX = this.x + direction.getDeltaX();
        int newY = this.y + direction.getDeltaY();
        return new Point(newX, newY);
    }

    /**
     * Returns the sum of the vertical distance and horizontal distance between
     * this Point and another Point.
     * 
     * @param other
     *            the Point to calculate the distance to
     * @return the sum of the vertical distance and horizontal distance between
     *         this Point and the other Point
     */
    public int manhattanDistance(Point other)
    {
        int xDiff = Math.abs(other.x - this.x);
        int yDiff = Math.abs(other.y - this.y);
        return xDiff + yDiff;
    }

    /**
     * Checks if this Point equals another object. Returns true when the other
     * object is a Point and has the same x and y coordinates as this Point.
     */
    @Override
    public boolean equals(Object o)
    {
        if (!(o instanceof Point))
        {
            return false;
        }
        Point other = (Point) o;
        return this.x == other.x && this.y == other.y;
    }

    @Override
    public int hashCode()
    {
        return this.getX() * this.getY();
    }
}
