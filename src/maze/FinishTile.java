package maze;

/**
 * A tile that indicates where players should try to get to.
 */
public class FinishTile implements Tile
{
    private static final long serialVersionUID = 1L;

    @Override
    public boolean canWalkOnTile()
    {
        return true;
    }
}
