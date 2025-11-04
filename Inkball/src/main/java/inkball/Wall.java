package inkball;

/**
 * The Wall class represents a wall in the Inkball game.
 * It extends ImgCoordinate, allowing it to have a position, sprite (image), and color.
 * The wall can be "crashed" 3 times, and its appearance changes based on the number of crashes.
 */
public class Wall extends ImgCoordinate{

    /**
     * The number of times the wall has been crashed into.
     */
    private int crashTimes;

    /**
     * Constructs a Wall object with a specified color and position.
     * The wall starts with 0 crashes and its sprite is loaded based on the provided color.
     *
     * @param color The color of the wall.
     * @param app The application context used to load the wall's sprite.
     * @param x The x-coordinate of the wall.
     * @param y The y-coordinate of the wall.
     */
    public Wall(int color, App app, float x, float y){
        this.crashTimes = 0;
        setColor(color);
        setSprite(app.loadImage("src/main/resources/inkball/wall" + getColor() + ".png"));
        setX(x);
        setY(y);
    }

    /**
     * Gets the number of times the wall has been crashed into.
     *
     * @return The current number of crash times.
     */
    public int getCrashTimes() {
        return crashTimes;
    }

    /**
     * Sets the number of crash times for the wall.
     *
     * @param crashTimes The new crash times value.
     */
    public void setCrashTimes(int crashTimes) {
        this.crashTimes = crashTimes;
    }

    /**
     * Updates the wall's state based on its own color or a collision with the ball color.
     * The wall's sprite changes depending on the number of times it has been crashed into.
     *
     * @param app The application context used to load the updated sprite.
     * @param color The color of the object that crashes into the wall.
     */
    public void crashWall(App app, int color){
        if (getColor() == 0){
            crashTimes++;
        } else {
            if (getColor() == color){
                crashTimes++;
            }
        }
        if (crashTimes == 1){
            setSprite(app.loadImage("src/main/resources/inkball/wallOneSmashed" + getColor() + ".png"));
        }
        if (crashTimes == 2){
            setSprite(app.loadImage("src/main/resources/inkball/wallTwoSmashed" + getColor() + ".png"));
        }
        if (crashTimes == 3){
            setSprite(app.loadImage("src/main/resources/inkball/tile.png"));
        }
    }
}
