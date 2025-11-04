package inkball;

/**
 * The Draw interface should be implemented by any class that wants to
 * provide a custom drawing behavior in the Inkball game.
 *
 * Classes that implement this interface should provide an implementation
 * for the draw method, which handles how the object will be visually represented
 * within the game.
 */
public interface Draw {

    /**
     * Draws the implementing object on the screen using the provided App context.
     *
     * @param app the application context in which the object will be drawn.
     *            This parameter is required for accessing the drawing environment.
     */
    void draw(App app);
}
