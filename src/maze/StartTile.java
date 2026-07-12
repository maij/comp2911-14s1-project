package maze;

/**
 * A tile that indicates where players start within a maze.
 */
public class StartTile implements Tile
{
    private static final long serialVersionUID = 1L;

    @Override
    public boolean canWalkOnTile()
    {
        return true;
    }
}
