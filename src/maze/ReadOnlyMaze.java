package maze;

/**
 * Represents a maze that can't be modified. Mazes have a finite width and
 * height, consist of a tile and item at every position, and a player at a
 * single position.
 */
public interface ReadOnlyMaze
{
    /**
     * Retrieve the width of this Maze.
     * 
     * @return The width as an int.
     */
    int getWidth();

    /**
     * Retrieves the height of this Maze.
     * 
     * @return The height as an int.
     */
    int getHeight();

    /**
     * Gets the Tile at the point (x, y) in the maze.
     * 
     * @param x
     *            the x coordinate of the location to check
     * @param y
     *            the y coordinate of the location to check
     * @return the Tile at the point (x, y)
     */
    Tile getTile(int x, int y);

    /**
     * Gets the item at the point (x, y) in the maze. May return null.
     * 
     * @param x
     *            the x coordinate
     * @param y
     *            the y coordinate
     * @return the Item at the point (x, y)
     */
    Item getItem(int x, int y);

    /**
     * Get the position of the tile that the player is on.
     * 
     * @return the position of the tile that the player is on
     */
    Point getPlayerPosition();

    /**
     * Check if a given position is within the bounds of the maze.
     * 
     * @param position
     *            the position to check
     * @return true if the position is in the maze, and false otherwise
     */
    boolean containsPosition(Point position);
}
