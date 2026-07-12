package maze;

import java.util.Random;

/**
 * This class adds Treasure items to mazes.
 */
public class TreasureGenerator
{
    private static final Random random = new Random();
    private static final Treasure[] treasureObjects =
    {
        new Treasure(1),
        new Treasure(3),
        new Treasure(5)
    };

    /**
     * Attempts to randomly add Treasure items to a maze. The value of treasure
     * is 1, 3 or 5.
     * 
     * @param maze
     *            the maze to add treasure to.
     */
    public static void generateTreasure(Maze maze)
    {
        if (maze == null)
        {
            throw new NullPointerException("maze is null");
        }
        int x;
        int y;
        int treasureIndex;
        int treasureRemaining = (maze.getHeight() * maze.getWidth()) / 10;
        while (treasureRemaining-- > 0)
        {
            x = random.nextInt(maze.getWidth());
            y = random.nextInt(maze.getHeight());
            if (maze.getTile(x, y) instanceof GroundTile && maze.getItem(x, y) == null)
            {
                treasureIndex = random.nextInt(treasureObjects.length);
                maze.setItem(x, y, treasureObjects[treasureIndex]);
            }
        }
    }
}
