package inkball;

/**
 * This class represents a 2D coordinate with x and y values.
 */
public class Coordinate {
    /**
     * The x-coordinate.
     */
    public float x;

    /**
     * The y-coordinate.
     */
    public float y;

    /**
     * Default constructor that initializes the coordinate to (0, 0).
     */
    public Coordinate() {
        x = 0;
        y = 0;
    }

    /**
     * Gets the x-coordinate value.
     *
     * @return The current x-coordinate.
     */
    public float getX() {
        return x;
    }

    /**
     * Sets the x-coordinate value.
     *
     * @param x The new x-coordinate value.
     */
    public void setX(float x) {
        this.x = x;
    }

    /**
     * Gets the y-coordinate value.
     *
     * @return The current y-coordinate.
     */
    public float getY() {
        return y;
    }

    /**
     * Sets the y-coordinate value.
     *
     * @param y The new y-coordinate value.
     */
    public void setY(float y) {
        this.y = y;
    }
}
