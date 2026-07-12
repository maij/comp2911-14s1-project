package maze;

/**
 * A tile that represents the ground, which players can walk over.
 */
public class GroundTile implements Tile
{
    private static final long serialVersionUID = 1L;

    @Override
    public boolean canWalkOnTile()
    {
        return true;
    }
}
