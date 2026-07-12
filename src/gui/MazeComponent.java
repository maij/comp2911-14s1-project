package gui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.EventObject;
import java.util.LinkedList;
import java.util.Queue;

import javax.swing.JPanel;
import javax.swing.Timer;

import maze.Point;
import maze.GroundTile;
import maze.Item;
import maze.MazeGameModel;
import maze.MazeListener;
import maze.Tile;
import maze.WallTile;

/**
 * A custom component that displays a Maze.
 */
@SuppressWarnings("serial")
public class MazeComponent extends JPanel
{
    private MazeGameModel model;
    private MazePainter painter;
    private MazeListener mazeListener;
    private final int preferredTileSize = 50;
    //View size is how far the player can see in every direction.
    private static final int MAX_VIEW_SIZE = 10;
    private static final int ANIMATION_DURATION = 150;
    private static final int ANIMATION_TIMER_DELAY = 30;
    private Queue<Point> animationPositions = new LinkedList<Point>();
    private Timer animationTimer;
    private Point fromPlayerPosition;
    private Point toPlayerPosition;
    private long animationStartTime;

    /**
     * Constructs a MazeComponent with no model set.
     * 
     * @param painter
     *            the MazePainter used to paint tiles, items and the player
     */
    public MazeComponent(MazePainter painter)
    {
        this(painter, null);
    }

    /**
     * Constructs a MazeComponent with the given model.
     * 
     * @param painter
     *            the MazePainter used to paint tiles, items and the player
     * @param model
     *            the model to use
     */
    public MazeComponent(MazePainter painter, MazeGameModel model)
    {
        this.painter = painter;
        this.mazeListener = this.getMazeListener();
        this.animationPositions = new LinkedList<Point>();
        this.animationTimer = new Timer(
                MazeComponent.ANIMATION_TIMER_DELAY,
                this.getAnimationActionListener());
        this.setModel(model);
    }
    
    /**
     * Create and return a MazeListener used to update the display when the
     * model changes.
     * 
     * @return a MazeListener used to update the display when the model changes
     */
    private MazeListener getMazeListener()
    {
        return new MazeListener()
        {
            @Override
            public void playerWalked(EventObject e)
            {
                MazeGameModel model = (MazeGameModel)e.getSource();
                MazeComponent.this.addAnimationPosition(model.getPlayerPosition());
            }

            @Override
            public void playerTeleported(EventObject e) 
            {
                MazeGameModel model = (MazeGameModel)e.getSource();
                MazeComponent.this.addAnimationPosition(model.getPlayerPosition());
            }
            
            @Override
            public void itemChanged(EventObject e) {
                MazeComponent.this.repaint();
            }

            @Override
            public void tileChanged(EventObject e) {
                MazeComponent.this.repaint();
            }

            @Override
            public void mazeRestarted(EventObject e)
            {
                MazeComponent.this.resetDisplay();
            }
        };
    }

    /**
     * Create and return an ActionListener to update the display for animations.
     * 
     * @return an ActionListener to update the display for animations.
     */
    private ActionListener getAnimationActionListener()
    {
        return new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent arg0)
            {
                MazeComponent.this.repaint();
            }
        };
    }
    
    /**
     * Add a player position to the animation queue.
     * 
     * @param position
     *            the position of the player
     */
    private void addAnimationPosition(Point position)
    {
        this.animationPositions.add(this.model.getPlayerPosition());
        if (!this.animationTimer.isRunning())
        {
            this.animationTimer.start();
            this.animationStartTime = System.currentTimeMillis();
            this.toPlayerPosition = this.animationPositions.remove();
        }
    }
    
    /**
     * Clear any current and pending animations.
     */
    private void resetDisplay()
    {
        this.animationTimer.stop();
        this.animationPositions.clear();
        if (this.model != null)
        {
            this.fromPlayerPosition = this.model.getPlayerPosition();
            this.toPlayerPosition = this.fromPlayerPosition;
        }
        this.repaint();
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        // Create a copy since we shouldn't make permanent changes to g.
        g = g.create();
        super.paintComponent(g);
        if (this.model == null)
        {
            return;
        }
        int maxWidth = this.getBounds().width;
        int maxHeight = this.getBounds().height;
        if (maxWidth <= 0 || maxHeight <= 0)
        {
            return;
        }

        //Remove animations which have completed.
        long timeElapsed = System.currentTimeMillis() - animationStartTime;
        if (this.animationTimer.isRunning())
        {
            while (timeElapsed >= MazeComponent.ANIMATION_DURATION)
            {
                if (animationPositions.isEmpty())
                {
                    this.animationTimer.stop();
                    this.fromPlayerPosition = this.toPlayerPosition;
                }
                else
                {
                    this.fromPlayerPosition = this.toPlayerPosition;
                    this.toPlayerPosition = animationPositions.remove();
                }
                timeElapsed -= MazeComponent.ANIMATION_DURATION;
                this.animationStartTime += MazeComponent.ANIMATION_DURATION;
            }
        }

        double playerX = fromPlayerPosition.getX();
        double playerY = fromPlayerPosition.getY();
        if (!fromPlayerPosition.equals(toPlayerPosition))
        {
            playerX += (toPlayerPosition.getX() - playerX) * timeElapsed / MazeComponent.ANIMATION_DURATION;
            playerY += (toPlayerPosition.getY() - playerY) * timeElapsed / MazeComponent.ANIMATION_DURATION;
        }

        int viewSize = this.getViewSize();
        int totalTileSize = viewSize * 2 + 1;

        int leftBound   = (int)playerX - viewSize - 1;
        int rightBound  = (int)playerX + viewSize + 2;
        int lowerBound  = (int)playerY - viewSize - 1;
        int upperBound  = (int)playerY + viewSize + 2;

        double tileWidth  = (double) maxWidth / totalTileSize;
        double tileHeight = (double) maxHeight / totalTileSize;

        int playerScreenX = (int)(viewSize * tileWidth);
        int playerScreenY = (int)(viewSize * tileHeight);
        for (int tileX = leftBound; tileX < rightBound; tileX++) 
        {
            for (int tileY = lowerBound; tileY < upperBound; tileY++) 
            {
                Point pos = new Point(tileX, tileY);
                Tile tile;
                Item item;
                if (this.model.containsPosition(pos))
                {
                    tile = this.model.getTile(tileX, tileY);
                    item = this.model.getItem(tileX, tileY);
                }
                else if ((tileX == -1  && tileY <= this.model.getHeight() && tileY >= -1) ||
                         (tileX == this.model.getWidth()  && tileY <= this.model.getHeight() && tileY >= -1) ||
                         (tileY == -1  && tileX <= this.model.getWidth() && tileX >= -1) ||
                         (tileY == this.model.getHeight()  && tileX <= this.model.getWidth() && tileX >= -1))
                {
                    // Draw places exterior to maze as walls
                    tile = new WallTile();
                    item = null;
                } else
                {
                    tile = new GroundTile();
                    item = null;
                }
                int screenX = (int) ((tileX - playerX) * tileWidth + playerScreenX);
                int screenY = (int) ((tileY - playerY) * tileHeight + playerScreenY);
                int nextScreenX = (int) ((tileX - playerX + 1) * tileWidth + playerScreenX);
                int nextScreenY = (int) ((tileY - playerY + 1) * tileHeight + playerScreenY);
                int width = nextScreenX - screenX;
                int height = nextScreenY - screenY;
                this.painter.paintTile(g, tile, screenX, screenY, width, height);
                if (item != null)
                {
                    this.painter.paintItem(g, item, screenX, screenY, width, height);
                }
            }   
        }
        int playerNextScreenX = (int)((viewSize + 1) * tileWidth);
        int playerNextScreenY = (int)((viewSize + 1) * tileHeight);
        int playerWidth = playerNextScreenX - playerScreenX;
        int playerHeight = playerNextScreenY - playerScreenY;
        this.painter.paintPlayer(g, playerScreenX, playerScreenY, playerWidth, playerHeight);
    }

    /**
     * Finds the number of tiles that the player can see in every direction.
     */
    private int getViewSize()
    {
        int preferredViewSize = Math.max(this.model.getWidth(), this.model.getHeight());
        return Math.min(preferredViewSize, MazeComponent.MAX_VIEW_SIZE);
    }

    @Override
    public Dimension getMinimumSize()
    {
        return new Dimension(0, 0);
    }

    @Override
    public Dimension getPreferredSize()
    {
        if (this.model == null)
        {
            return this.getMinimumSize();
        }
        int width  = this.preferredTileSize * (this.getViewSize() * 2 + 1);
        int height = this.preferredTileSize * (this.getViewSize() * 2 + 1);
        return new Dimension(width, height);
    }

    /**
     * Set the model used by this MazeComponent.
     * 
     * @param model
     *            the model to use
     */
    public void setModel(MazeGameModel model)
    {
        if (model == this.model)
        {
            return;
        }
        if (this.model != null)
        {
            this.model.removeMazeListener(this.mazeListener);
        }
        this.model = model;
        if (this.model != null)
        {
            this.model.addMazeListener(this.mazeListener);
        }
        this.invalidate();
        this.resetDisplay();
    }

    /**
     * Get the model currently used by this MazeComponent.
     * 
     * @return the model currently used by this MazeComponent
     */
    public MazeGameModel getModel()
    {
        return this.model;
    }
}
