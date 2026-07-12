package gui;

import java.awt.Graphics;

import maze.Item;
import maze.Tile;

/**
 * Paints components of a maze (tiles, items, player).
 */
public interface MazePainter
{
    /**
     * Draw a given tile in a rectangle.
     * 
     * @param g
     *            the graphics object to paint on
     * @param tile
     *            the tile to paint
     * @param x
     *            the left-most pixel to draw on
     * @param y
     *            the top-most pixel to draw on
     * @param width
     *            the width of the tile in pixels
     * @param height
     *            the height of the tile in pixels
     */
    void paintTile(Graphics g, Tile tile, int x, int y, int width, int height);

    /**
     * Draw a given item in a rectangle.
     * 
     * @param g
     *            the graphics object to paint on
     * @param item
     *            the item to paint
     * @param x
     *            the left-most pixel to draw on
     * @param y
     *            the top-most pixel to draw on
     * @param width
     *            the width of the item in pixels
     * @param height
     *            the height of the item in pixels
     */
    void paintItem(Graphics g, Item item, int x, int y, int width, int height);

    /**
     * Draw the player in a rectangle.
     * 
     * @param g
     *            the graphics object to paint on
     * @param x
     *            the left-most pixel to draw on
     * @param y
     *            the top-most pixel to draw on
     * @param width
     *            the width of the player in pixels
     * @param height
     *            the height of the player in pixels
     */
    void paintPlayer(Graphics g, int x, int y, int width, int height);
}
