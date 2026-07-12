package maze;

import java.io.Serializable;

/**
 * Represents the physical properties of a tile within a maze. A tile is the
 * smallest unit of area in a maze. Examples are wall tiles and portal tiles.
 * 
 * Tiles should all be immutable.
 */
public interface Tile extends Serializable
{
    /**
     * Check if players are able to walk on this Tile.
     * 
     * @return true if players are able to walk on this tile, false otherwise
     */
    public abstract boolean canWalkOnTile();
}
