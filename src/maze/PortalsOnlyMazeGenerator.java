package maze;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Random;

/**
 * Generates mazes consisting almost completely of portals.
 */
public class PortalsOnlyMazeGenerator
{
    /**
     * Generate a maze that almost completely composed of portals. The mazes are
     * always solvable, and it's probably impossible to get stuck.
     * 
     * @param width
     *            the width of the maze to generate
     * @param height
     *            the height of the maze to generate
     */
    public static Maze generateMaze(int width, int height)
    {
        ArrayMaze maze = new ArrayMaze(width, height, new GroundTile());
        ArrayList<Point> frontier = new ArrayList<Point>();
        HashSet<Point> checked = new HashSet<Point>();
        HashMap<Point, Point> portalPairs = new HashMap<Point, Point>();
        Random rng = new Random();
        int portalGroupNumber = 0;
        ArrayList<Point> positions = new ArrayList<Point>();
        for (int x = 0; x < width; x++)
        {
            for (int y = 0; y < height; y++)
            {
                positions.add(new Point(x, y));
            }
        }
        Point start = positions.remove(rng.nextInt(positions.size()));
        maze.setPlayerPosition(start);
        frontier.add(start);
        while (positions.size() >= 2)
        {
            Point pos1 = positions.remove(rng.nextInt(positions.size()));
            Point pos2 = positions.remove(rng.nextInt(positions.size()));
            portalPairs.put(pos1, pos2);
            portalPairs.put(pos2, pos1);
        }
        Point lastPath = start;
        while (!frontier.isEmpty())
        {
            Point curr = frontier.remove(rng.nextInt(frontier.size()));
            if (curr.equals(start))
            {
                maze.setTile(curr, new StartTile());
            }
            else
            {
                Point other = portalPairs.get(curr);
                if (other == null)
                {
                    // leave curr as a ground tile.
                }
                else
                {
                    maze.setTile(curr, new PortalTile(other, portalGroupNumber));
                    maze.setTile(other, new PortalTile(curr, portalGroupNumber));
                    portalGroupNumber++;
                    checked.add(curr);
                    frontier.remove(other);
                    curr = other;
                }
            }
            lastPath = curr;
            checked.add(curr);
            for (Direction d : Direction.values())
            {
                Point adj = curr.add(d);
                if (!checked.contains(adj) && maze.containsPosition(adj)
                        && !frontier.contains(adj))
                {
                    frontier.add(adj);
                }
            }
        }
        maze.setTile(lastPath, new FinishTile());
        return maze;
    }
}
