package maze;

/**
 * Stores arguments required for maze generation.
 */
public class MazeGenerationArgs
{
    private Object mazeType;
    private int width;
    private int height;
    private boolean generateTreasure;
    private double portalProbability;

    /**
     * Constructs a MazeGenerationArgs with the given values and a
     * portalProbability of 0.0.
     * 
     * @param mazeType
     *            an object representing the type of maze to generate
     * @param width
     *            the desired maze width
     * @param height
     *            the desired maze height
     * @param generateTreasure
     *            true if treasure should be generated
     */
    public MazeGenerationArgs(Object mazeType, int width, int height,
            boolean generateTreasure)
    {
        this(mazeType, width, height, generateTreasure, 0);
    }

    /**
     * Constructs a MazeGenerationArgs with the given values.
     * 
     * @param mazeType
     *            an object representing the type of maze to generate
     * @param width
     *            the desired maze width
     * @param height
     *            the desired maze height
     * @param generateTreasure
     *            true if treasure should be generated
     * @param portalProbability
     *            the chance of portals being generated. The exact meaning
     *            depends on the maze generation algorithm.
     */
    public MazeGenerationArgs(Object mazeType, int width, int height,
            boolean generateTreasure, double portalProbability)
    {
        this.mazeType = mazeType;
        this.width = width;
        this.height = height;
        this.generateTreasure = generateTreasure;
        this.portalProbability = portalProbability;
    }

    /**
     * Gets the type of maze to generate.
     * 
     * @return the type of maze to generate
     */
    public Object getMazeType()
    {
        return this.mazeType;
    }

    /**
     * Gets the desired maze width.
     * 
     * @return the desired maze width
     */
    public int getWidth()
    {
        return this.width;
    }

    /**
     * Gets the desired maze height.
     * 
     * @return the desired maze height
     */
    public int getHeight()
    {
        return this.height;
    }

    /**
     * Gets whether treasure should be generated.
     * 
     * @return whether treasure should be generated
     */
    public boolean getGenerateTreasure()
    {
        return this.generateTreasure;
    }

    /**
     * Gets the chance of portals being generated.
     * 
     * @return the chance of portals being generated
     */
    public double getPortalProbability()
    {
        return this.portalProbability;
    }
}
