package maze;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;

/**
 * Generate a maze using Randomised Prim's Algorithm. The generated maze will
 * contain no cycles and will be solvable from any position (so players can't
 * get stuck).
 */
public class PrimsMazeGenerator
{
    private static Random rnd = new Random();

    private static Direction[] directions = Direction.values();

    private static Tile start = new StartTile();
    private static Tile finish = new FinishTile();
    private static Tile wall = new WallTile();
    private static Tile path = new GroundTile();

    private ArrayMaze maze;
    private Point lastPath;
    private HashSet<Point> checked;
    // We store frontier positions in both a list and a set. This allows us to
    // add elements, remove random elements, and check for containment all in
    // constant time.
    private ArrayList<Point> frontierList;
    private HashSet<Point> frontierSet;
    private int portalGroupNumber;

    /**
     * Generate a maze using Randomised Prim's Algorithm.
     * 
     * @param width
     *            the width of the maze to generate
     * @param height
     *            the height of the meze to generate
     * @param portalProbability
     *            the chance from 0.0 (0%) to 1.0 (100%) of trying to generate a
     *            portal instead of a path. Note that it's possible to "fail" to
     *            generate a portal, in which case a normal path will be used.
     * @return the Maze that was generated
     */
    public Maze generateMaze(int width, int height, double portalProbability)
    {
        this.checked = new HashSet<Point>();
        this.frontierList = new ArrayList<Point>();
        this.frontierSet = new HashSet<Point>();
        this.maze = new ArrayMaze(width, height, wall);

        Point startPos = this.getRandomPosition();
        maze.setPlayerPosition(startPos);
        this.setPathTile(startPos, PrimsMazeGenerator.start);

        portalGroupNumber = 0;

        while (!frontierList.isEmpty())
        {
            Point curr = removeRandomFrontier();
            if (curr == null)
            {
                continue;
            }
            if (hasTwoOrMoreAdjacentPaths(curr))
            {
                this.setWallTile(curr, PrimsMazeGenerator.wall);
            }
            else if (PrimsMazeGenerator.rnd.nextFloat() < portalProbability)
            {
                Point target = null;
                Direction direction = null;
                boolean foundTarget = false;
                // Try a few times to find a portal target.
                for (int i = 0; i < 3; i++)
                {
                    target = this.getRandomPosition();
                    direction = this.getRandomDirection();
                    if (isValidPortalTarget(curr, target, direction))
                    {
                        addPortalPair(curr, target, direction);
                        foundTarget = true;
                        break;
                    }
                }
                if (foundTarget)
                {
                    addPortalPair(curr, target, direction);
                }
                else
                {
                    this.setPathTile(curr, PrimsMazeGenerator.path);
                }
            }
            else
            {
                this.setPathTile(curr, PrimsMazeGenerator.path);
            }

        }
        maze.setTile(lastPath, PrimsMazeGenerator.finish);
        return maze;
    }

    /**
     * Checks if it's okay to generate a pair of portals at the given positions,
     * with a path next to targetPortal in the given direction. Returns true if
     * it would create no loops or unsolvable mazes, and returns false
     * otherwise.
     * 
     * Runs in O(1).
     */
    private boolean isValidPortalTarget(Point sourcePortal, Point targetPortal,
            Direction exitDirection)
    {
        Point exit = targetPortal.add(exitDirection);
        if (!maze.containsPosition(targetPortal)
                || !maze.containsPosition(exit))
        {
            return false;
        }
        if (checked.contains(targetPortal) || checked.contains(exit))
        {
            return false;
        }
        if (frontierSet.contains(targetPortal) || frontierSet.contains(exit))
        {
            return false;
        }
        if (sourcePortal.manhattanDistance(targetPortal) <= 1)
        {
            return false;
        }
        if (sourcePortal.manhattanDistance(exit) <= 1)
        {
            return false;
        }
        return true;
    }

    /**
     * Add a pair of portals. The portals will each have 3 walls and 1 path tile
     * around them.
     * 
     * This should only be called if isValidPortalTarget() with the same
     * arguments returns true.
     * 
     * Runs in O(1).
     * 
     * @param source
     *            the portal connected to generated paths
     * @param target
     *            the portal not connected to any generated paths
     * @param exitDirection
     *            the direction of the tile adjacent to target portal
     */
    private void addPortalPair(Point source, Point target, Direction exitDirection)
    {
        this.setPortalTile(source, new PortalTile(target, portalGroupNumber));
        this.setPortalTile(target, new PortalTile(source, portalGroupNumber));
        portalGroupNumber++;
        Point exit = target.add(exitDirection);
        this.setPathTile(exit, PrimsMazeGenerator.path);

        for (Direction d : PrimsMazeGenerator.directions)
        {
            // Add walls around source portal
            Point adjSource = source.add(d);
            if (maze.containsPosition(adjSource)
                    && !checked.contains(adjSource))
            {
                setWallTile(adjSource, PrimsMazeGenerator.wall);
                removeFrontier(adjSource);
            }

            // Add walls around target portal
            if (d != exitDirection)
            {
                Point adjTarget = target.add(d);
                if (maze.containsPosition(adjTarget)
                        && !checked.contains(adjTarget))
                {
                    setWallTile(adjTarget, PrimsMazeGenerator.wall);
                    removeFrontier(adjTarget);
                }
            }
            // Add positions adjacent to exit to frontier
            if (d != exitDirection.getOpposite())
            {
                Point adjPos = exit.add(d);
                if (maze.containsPosition(adjPos) && !checked.contains(adjPos)
                        && !frontierSet.contains(adjPos))
                {
                    addFrontier(adjPos);
                }
            }
        }
    }

    /**
     * Returns true if the given pos is adjacent to two or more previously set
     * path tiles (tiles that can be walked over), and false otherwise. Runs in
     * O(1).
     */
    private boolean hasTwoOrMoreAdjacentPaths(Point pos)
    {
        int paths = 0;
        for (Direction direction : PrimsMazeGenerator.directions)
        {
            Point adjPos = pos.add(direction);
            if (this.checked.contains(adjPos)
                    && this.maze.getTile(adjPos).canWalkOnTile())
            {
                paths++;
                if (paths > 1)
                {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Adds a position to the frontier.
     * 
     * @param pos
     *            the position to add to the frontier
     */
    private void addFrontier(Point pos)
    {
        frontierList.add(pos);
        frontierSet.add(pos);
    }

    /**
     * Removes and returns a random element from the frontier. May return null
     * when the randomly chosen element was already removed by removeFrontier().
     * 
     * Runs in O(1).
     * 
     * @returns a Point in the frontier, or null if the chosen element was
     *          already removed by removeFrontier().
     */
    private Point removeRandomFrontier()
    {
        int i = rnd.nextInt(frontierList.size());
        int lastI = frontierList.size() - 1;
        Point result = frontierList.get(i);
        frontierList.set(i, frontierList.get(lastI));
        frontierList.remove(lastI);
        if (!frontierSet.contains(result))
        {
            return null;
        }
        frontierSet.remove(result);
        return result;
    }

    /**
     * Removes a specific element from the frontier.
     * 
     * Note: Without an index, it takes O(n) time to remove a specific element
     * directly from the frontier. So instead we just remove it from frontierSet
     * and when it is randomly removed later we know it should be ignored
     * because it's not in frontierSet.
     * 
     * @param pos
     *            a Point with the position to be removed from the frontier
     */
    private void removeFrontier(Point pos)
    {
        frontierSet.remove(pos);
    }

    /**
     * Sets the tile at pos to the given wall tile, and marks the pos as
     * checked.
     * 
     * Runs in O(1).
     */
    private void setWallTile(Point pos, Tile tile)
    {
        this.maze.setTile(pos, tile);
        this.checked.add(pos);
    }

    /**
     * Sets the tile at pos to the given portal tile, and marks the pos as
     * checked.
     * 
     * Runs in O(1).
     */
    private void setPortalTile(Point pos, Tile tile)
    {
        this.maze.setTile(pos, tile);
        this.checked.add(pos);
    }

    /**
     * Sets the tile at pos in the maze to the given tile, marks pos as checked,
     * adds positions adjacent to pos to the frontier, and sets lastPath.
     * 
     * Runs in O(1).
     */
    private void setPathTile(Point pos, Tile tile)
    {
        checked.add(pos);
        maze.setTile(pos, tile);

        for (Direction direction : directions)
        {
            Point adjPos = pos.add(direction);
            if (maze.containsPosition(adjPos) && !checked.contains(adjPos)
                    && !frontierSet.contains(adjPos))
            {
                frontierList.add(adjPos);
                frontierSet.add(adjPos);
            }
        }
        lastPath = pos;
    }

    /**
     * Gets a random position within this.maze.
     * 
     * @return a Point object chosen randomly from all positions within
     *         this.maze.
     */
    private Point getRandomPosition()
    {
        return new Point(rnd.nextInt(maze.getWidth()), rnd.nextInt(maze
                .getHeight()));
    }

    /**
     * Gets a random Direction from Direction.values().
     * 
     * @return a Direction object chosen randomly from Direction.values()
     */
    private Direction getRandomDirection()
    {
        int i = rnd.nextInt(PrimsMazeGenerator.directions.length);
        return PrimsMazeGenerator.directions[i];
    }
}
