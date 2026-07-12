package maze;

import java.util.EventListener;
import java.util.EventObject;

/**
 * An interface to listen for specific MazeGameModel events.
 */
public interface MazeListener extends EventListener
{
    /**
     * An event for when model.restart() is called.
     */
    void mazeRestarted(EventObject e);

    /**
     * An event for when the player walks to an adjacent tile.
     * @param e An EventObject object.
     */
    void playerWalked(EventObject e);

    /**
     * An event for when the player teleports through a portal.
     * @param e An EventObject object.
     */
    void playerTeleported(EventObject e);

    /**
     * An event for when a tile changes.
     * @param e An EventObject object.
     */
    void tileChanged(EventObject e);

    /**
     * An event for when an item changes (added, removed, or replaced).
     * @param e An EventObject object.
     */
    void itemChanged(EventObject e);
}
