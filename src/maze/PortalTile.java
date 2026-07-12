package maze;

/**
 * A tile that represents a portal, which teleports players to another position
 * in the maze.
 */
public class PortalTile implements Tile
{
    private static final long serialVersionUID = 1L;

    private Point target;
    private int portalGroupNumber;

    /**
     * Constructs a PortalTile that teleports the player to the given target
     * location.
     * 
     * @param target
     *            the position where players are teleported to
     * @param portalGroupNumber
     *            portals with the same portal group number should be displayed
     *            in a way that indicates they are related.
     */
    public PortalTile(Point target, int portalGroupNumber)
    {
        this.target = target;
        this.portalGroupNumber = portalGroupNumber;
    }

    @Override
    public boolean canWalkOnTile()
    {
        return true;
    }

    /**
     * Gets the position that players should be teleported to.
     * 
     * @return the position that players should be teleported to
     */
    public Point getTarget()
    {
        return this.target;
    }

    /**
     * Gets the portal group number. PortalTiles with the same portal group
     * number should be displayed in a way that indicates they are related.
     * 
     * @return the portal group number of this portal
     */
    public int getPortalGroupNumber()
    {
        return this.portalGroupNumber;
    }
}
