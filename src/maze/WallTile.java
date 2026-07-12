package maze;

/**
 * A tile that represents a wall, which players cannot walk over.
 */
public class WallTile implements Tile
{
    private static final long serialVersionUID = 1L;

    @Override
    public boolean canWalkOnTile()
    {
        return false;
    }
}
