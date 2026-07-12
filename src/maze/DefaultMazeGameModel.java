package maze;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.EventObject;

import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.EventListenerList;

/**
 * The default implementation of MazeGameModel. ChangeEvents are fired whenever
 * any change occurs, and MazeListener events are fired for specific events.
 * <p>
 * The game rules are:
 * <ul>
 * <li>Players can only move to tiles where tile.canWalkOnTile() returns true.
 * <li>Players collect Treasure items to increase their score by
 * treasure.getValue().
 * <li>Players finish when they are at a FinishTile.
 * </ul>
 */
public class DefaultMazeGameModel implements MazeGameModel
{
    private static final long serialVersionUID = 1L;

    private Maze initialMaze;
    private Maze maze;
    private int score;
    private final int totalScore;
    protected transient EventListenerList changeListeners;

    /**
     * Construct a DefaultMazeGameModel that uses the specified maze.
     * 
     * @param maze
     *            the initial maze state. A copy will be made and stored
     *            internally.
     */
    public DefaultMazeGameModel(Maze maze)
    {
        this.initialMaze = new ArrayMaze(maze);
        this.maze = new ArrayMaze(initialMaze);
        this.score = 0;
        int tempScore = 0;
        for (int i = 0; i < maze.getWidth(); i++)
        {
            for (int j = 0; j < maze.getHeight(); j++)
            {
                if (maze.getItem(i, j) instanceof Treasure)
                {
                    tempScore += ((Treasure) maze.getItem(i, j)).getValue();
                }
            }
        }
        this.totalScore = tempScore;
        this.changeListeners = new EventListenerList();
        this.collectItem();
    }

    @Override
    public int getWidth()
    {
        return this.maze.getWidth();
    }

    @Override
    public int getHeight()
    {
        return this.maze.getHeight();
    }

    @Override
    public Tile getTile(int x, int y)
    {
        return this.maze.getTile(x, y);
    }

    @Override
    public Item getItem(int x, int y)
    {
        return this.maze.getItem(x, y);
    }

    @Override
    public Point getPlayerPosition()
    {
        return this.maze.getPlayerPosition();
    }

    @Override
    public boolean containsPosition(Point position)
    {
        return this.maze.containsPosition(position);
    }

    @Override
    public boolean canMovePlayer(Direction direction)
    {
        Point nextPosition = this.maze.getPlayerPosition().add(direction);
        Tile nextTile = maze.getTile(nextPosition.getX(), nextPosition.getY());
        return nextTile != null && nextTile.canWalkOnTile();
    }

    /**
     * Moves the player if possible and collects the item at the new position.
     * Movement is only allowed if the tile next to the player in the given
     * direction can be walked on.
     */
    @Override
    public void movePlayer(Direction direction)
    {
        Point nextPosition = this.maze.getPlayerPosition().add(direction);
        Tile nextTile = maze.getTile(nextPosition.getX(), nextPosition.getY());
        if (nextTile == null || !nextTile.canWalkOnTile())
        {
            return;
        }
        // Walk to next tile
        maze.setPlayerPosition(nextPosition);
        this.firePlayerWalkedEvent();
        // Then teleport if it's a portal.
        if (nextTile instanceof PortalTile)
        {
            maze.setPlayerPosition(((PortalTile) nextTile).getTarget());
            this.firePlayerTeleportedEvent();
        }
        this.collectItem();
        this.fireChangeEvent();
    }

    /**
     * Gets the current score of the player, which is simply the sum of Treasure
     * values of Treasure collected so far.
     */
    @Override
    public int getScore()
    {
        return this.score;
    }

    @Override
    public int getTotalScore()
    {
        return this.totalScore;
    }

    @Override
    public boolean isPlayerAtFinish()
    {
        Point playerPos = this.maze.getPlayerPosition();
        Tile tile = this.maze.getTile(playerPos.getX(), playerPos.getY());
        return tile instanceof FinishTile;
    }

    @Override
    public void restart()
    {
        this.maze = new ArrayMaze(this.initialMaze);
        this.score = 0;
        this.fireMazeRestartedEvent();
        this.fireChangeEvent();
    }

    @Override
    public void addChangeListener(ChangeListener e)
    {
        this.changeListeners.add(ChangeListener.class, e);
    }

    @Override
    public void removeChangeListener(ChangeListener e)
    {
        this.changeListeners.remove(ChangeListener.class, e);
    }

    /**
     * Gets all the the <code>ChangeListener</code>s that were added with
     * <code>this.addChangeListener()</code> and haven't been removed.
     * 
     * @return all the current <code>ChangeListener</code>s
     */
    public ChangeListener[] getChangeListeners()
    {
        return this.changeListeners.getListeners(ChangeListener.class);
    }

    @Override
    public void addMazeListener(MazeListener e)
    {
        this.changeListeners.add(MazeListener.class, e);
    }

    @Override
    public void removeMazeListener(MazeListener e)
    {
        this.changeListeners.remove(MazeListener.class, e);
    }

    /**
     * Gets all the the <code>MazeListener</code>s that were added with
     * <code>this.addMazeListener()</code> and haven't been removed.
     * 
     * @return all the current <code>MazeListener</code>s
     */
    public MazeListener[] getMazeListeners()
    {
        return this.changeListeners.getListeners(MazeListener.class);
    }

    protected void fireMazeRestartedEvent()
    {
        EventObject event = new EventObject(this);
        for (MazeListener listener : this.getMazeListeners())
        {
            listener.mazeRestarted(event);
        }
    }

    protected void firePlayerWalkedEvent()
    {
        EventObject event = new EventObject(this);
        for (MazeListener listener : this.getMazeListeners())
        {
            listener.playerWalked(event);
        }
    }

    protected void firePlayerTeleportedEvent()
    {
        EventObject event = new EventObject(this);
        for (MazeListener listener : this.getMazeListeners())
        {
            listener.playerTeleported(event);
        }
    }

    protected void fireItemChangedEvent()
    {
        EventObject event = new EventObject(this);
        for (MazeListener listener : this.getMazeListeners())
        {
            listener.itemChanged(event);
        }
    }

    protected void fireTileChangedEvent()
    {
        EventObject event = new EventObject(this);
        for (MazeListener listener : this.getMazeListeners())
        {
            listener.tileChanged(event);
        }
    }

    protected void fireChangeEvent()
    {
        ChangeEvent changeEvent = new ChangeEvent(this);
        for (ChangeListener listener : this.getChangeListeners())
        {
            listener.stateChanged(changeEvent);
        }
    }

    /**
     * Collect the item at the player's current position if there is one. Fires
     * an itemChanged event if an item is collected, but does not fire a change
     * event.
     */
    private void collectItem()
    {
        Point playerPosition = this.maze.getPlayerPosition();
        Item item = this.maze.getItem(playerPosition.getX(),
                playerPosition.getY());
        if (item != null && item instanceof Treasure)
        {
            this.score += ((Treasure) item).getValue();
            this.maze.setItem(playerPosition.getX(), playerPosition.getY(),
                    null);
            this.fireItemChangedEvent();
        }
    }

    private void readObject(ObjectInputStream stream) throws IOException,
            ClassNotFoundException
    {
        stream.defaultReadObject();
        // Since changeListeners is transient, it is not serialised. Therefore
        // we need to initialise it here so it's not null after deserialisation.
        this.changeListeners = new EventListenerList();
    }
}
