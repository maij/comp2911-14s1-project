package maze;

/**
 * Represents a maze using 2D arrays.
 */
public class ArrayMaze implements Maze
{
    private static final long serialVersionUID = 2L;

    private Tile[][] map;
    private Item[][] items;

    private int width;
    private int height;
    private Point playerPosition;

    /**
     * Constructs a new ArrayMaze with the given width and height, with all
     * tiles set to fillTile, all items set to null, and the player position set
     * to (0, 0).
     * 
     * @param width
     *            The width of this Maze
     * @param height
     *            The height of this Maze
     * @param fillTile
     *            the tile to use for every position in this Maze
     */
    public ArrayMaze(int width, int height, Tile fillTile)
    {
        if (width < 1)
        {
            throw new IllegalArgumentException("width must be >= 1");
        }
        if (height < 1)
        {
            throw new IllegalArgumentException("height must be >= 1");
        }
        this.width = width;
        this.height = height;
        this.playerPosition = new Point(0, 0);

        map = new Tile[width][height];

        for (int i = 0; i < width; i++)
        {
            for (int j = 0; j < height; j++)
            {
                this.setTile(i, j, fillTile);
            }
        }

        this.items = new Item[width][height];
    }

    /**
     * Constructs an ArrayMaze with the same tiles, items and player position as
     * the given maze.
     * 
     * This constructor requires maze.getWidth() >= 1, maze.getHeight() >= 1,
     * and this.containsPosition(maze.getPlayerPosition()) == true.
     * 
     * @param maze
     *            the maze to copy.
     */
    public ArrayMaze(Maze maze)
    {
        this.width = maze.getWidth();
        this.height = maze.getHeight();
        if (width < 1)
        {
            throw new IllegalArgumentException("width must be >= 1");
        }
        if (height < 1)
        {
            throw new IllegalArgumentException("height must be >= 1");
        }
        this.playerPosition = maze.getPlayerPosition();
        if (!this.containsPosition(this.playerPosition))
        {
            throw new IllegalArgumentException(
                    "maze player position is invalid.");
        }
        this.map = new Tile[width][height];
        for (int i = 0; i < width; i++)
        {
            for (int j = 0; j < height; j++)
            {
                this.setTile(i, j, maze.getTile(i, j));

            }
        }
        this.items = new Item[width][height];
        for (int i = 0; i < width; i++)
        {
            for (int j = 0; j < height; j++)
            {
                this.setItem(i, j, maze.getItem(i, j));
            }
        }
    }

    @Override
    public int getWidth()
    {
        return width;
    }

    @Override
    public int getHeight()
    {
        return height;
    }

    /**
     * Convenience method for calling this.getTile(position.getX(), position.getY());
     */
    public Tile getTile(Point position)
    {
        return this.getTile(position.getX(), position.getY());
    }

    @Override
    public Tile getTile(int x, int y)
    {
        if (!this.containsPosition(x, y))
            if (x < 0 || x >= this.width)
            {
                return null;
            }
        if (y < 0 || y >= this.height)
        {
            return null;
        }
        return map[x][y];
    }

    /**
     * Convenience method for calling this.setTile(position.getX(),
     * position.getY(), tile);
     */
    public void setTile(Point position, Tile tile)
    {
        this.setTile(position.getX(), position.getY(), tile);
    }

    @Override
    public void setTile(int x, int y, Tile tile)
    {
        map[x][y] = tile;
    }

    /**
     * Convenience method for calling this.getItem(position.getX(),
     * position.getY());
     */
    public Item getItem(Point position)
    {
        return this.getItem(position.getX(), position.getY());
    }

    @Override
    public Item getItem(int x, int y)
    {
        return this.items[x][y];
    }

    /**
     * Convenience method for calling this.setItem(position.getX(),
     * position.getY(), item);
     */
    public void setItem(Point position, Item item)
    {
        this.setItem(position.getX(), position.getY(), item);
    }

    @Override
    public void setItem(int x, int y, Item item)
    {
        this.items[x][y] = item;
    }

    @Override
    public Point getPlayerPosition()
    {
        return this.playerPosition;
    }

    @Override
    public void setPlayerPosition(Point position)
    {
        this.playerPosition = position;
    }

    /**
     * Convenience method for calling this.containsPosition(new Point(x, y)).
     * 
     * @param x
     *            the x coordinate
     * @param y
     *            the y coordinate
     * @return true if this Maze contains the point (x, y), false otherwise.
     */
    public boolean containsPosition(int x, int y)
    {
        return this.containsPosition(new Point(x, y));
    }

    @Override
    public boolean containsPosition(Point position)
    {
        int x = position.getX();
        if (x < 0 || x >= this.width)
        {
            return false;
        }
        int y = position.getY();
        if (y < 0 || y >= this.height)
        {
            return false;
        }
        return true;
    }
}
