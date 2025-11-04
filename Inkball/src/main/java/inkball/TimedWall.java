package inkball;

/**
 * The TimedWall class extends the Wall class to include a time-based decay.
 * As time progresses, the wall's appearance changes based on the remaining time.
 */
public class TimedWall extends Wall {

    /**
     * The wall state.
     * It reveals the remaining time which equal to 5 * state before the wall disappears.
     */
    public int state;

    /**
     * The frame count used to control the timing of the wall's updates.
     */
    public int frame;

    /**
     * Constructs a TimedWall object at the specified coordinates.
     * The wall starts with a set state of 4 units, and its initial sprite is loaded based on the state.
     * Set crashTimes to 4 means it can not disappear by the number of collisions.
     *
     * @param app The application context used to load the wall's sprite.
     * @param x The x-coordinate of the timed wall.
     * @param y The y-coordinate of the timed wall.
     */
    public TimedWall(App app, float x, float y) {
        super(0, app, x, y);
        this.state = 4;
        this.setCrashTimes(4);
        setSprite(app.loadImage("src/main/resources/inkball/timedWall" + state + ".png"));
        setX(x);
        setY(y);
    }

    /**
     * Updates the state of the TimedWall as time progresses.
     * Every 5 seconds, the wall's state changes,
     * and the sprite changes to reflect the new state.
     *
     * @param app The application context used to manage the game's timing and state.
     */
    public void tick(App app) {
        frame++;
        if (frame >= 5 * App.FPS) {
            frame = 0;
            state--;
            if (state >= 0){
                setSprite(app.loadImage("src/main/resources/inkball/timedWall" + state + ".png"));
            }
        }
    }
}
