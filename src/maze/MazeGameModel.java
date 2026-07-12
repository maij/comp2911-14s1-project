package maze;

import java.io.Serializable;

import javax.swing.event.ChangeListener;

/**
 * Interface for a class that implements the logic for a maze game, and fires
 * events when the maze changes.
 */
public interface MazeGameModel extends ReadOnlyMaze, Serializable
{

    /**
     * Check if the player is able to move in a specific direction.
     * 
     * @param direction
     *            the direction to check
     * @return true if the player can move in the direction, false otherwise.
     */
    boolean canMovePlayer(Direction direction);

    /**
     * Move the player one tile in the specified direction.
     * 
     * @param direction
     *            the direction to move the player in
     */
    void movePlayer(Direction direction);

    /**
     * Get the score of the player (which could for example increase when
     * treasure is collected).
     * 
     * @return the current score of the player
     */
    public int getScore();
    
    /**
     * Get the total possible score attainable from this maze.
     * @return the total score attainable of the maze.
     */
    public int getTotalScore();

    /**
     * Checks if the player is at the finish tile of the maze.
     * 
     * @return true if the player is at the finish tile, false otherwise
     */
    public boolean isPlayerAtFinish();

    /**
     * Reset the state of the maze to the original state, and reset the score.
     */
    public void restart();

    /**
     * Add an event listener to listen for any change in the model.
     */
    public void addChangeListener(ChangeListener e);

    /**
     * Remove an event listener that was added with addChangeListener().
     */
    public void removeChangeListener(ChangeListener e);

    /**
     * Add an event listener to listen for specific changes in the model.
     */
    public void addMazeListener(MazeListener e);

    /**
     * Remove an event listener that was added with addMazeListener().
     */
    public void removeMazeListener(MazeListener e);
}
