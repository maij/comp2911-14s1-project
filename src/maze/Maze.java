package maze;

import java.io.Serializable;

/**
 * Represents a maze that can be modified. Mazes have a finite width and height,
 * consist of a tile and item at every position, and a player at a single
 * position.
 */
public interface Maze extends ReadOnlyMaze, Serializable
{
    /**
     * Retrieves the height of this Maze.
     * 
     * @return an int containing the height of this Maze
     */
    int getHeight();

    /**
     * Sets the tile at the point (x, y). Replaces any tile that already exists
     * at the given point. tile may be null.
     * 
     * @param x
     *            the x coordinate
     * @param y
     *            the y coordinate
     * @param tile
     *            the tile to use at the point (x, y)
     */
    void setTile(int x, int y, Tile tile);

    /**
     * Sets the item at the point (x, y). Replaces any item that already exists
     * at the given point. item may be null.
     * 
     * @param x
     *            the x coordinate
     * @param y
     *            the y coordinate
     * @param item
     *            the item to place at the point (x, y).
     */
    void setItem(int x, int y, Item item);

    /**
     * Moves the player to be on the tile with the specified position.
     * 
     * @param position
     *            the position of the tile to place the player on
     */
    void setPlayerPosition(Point position);
}
