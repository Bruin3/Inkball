package inkball;

/**
 * The Time class represents the game timer in the Inkball game.
 * It tracks the elapsed time, displays the remaining time, and handles frame-based time updates.
 * The class also manages the wall change when current level is over. Additionally, it implements
 * the Draw interface to provide a custom drawing behavior for the score.
 */
public class Time extends Coordinate implements Draw{

    /**
     * The current game time in seconds.
     */
    private int time;

    /**
     * The name associated with the timer, typically displayed as "Time".
     */
    private String name;

    /**
     * The frame count used to determine time updates.
     */
    private int frame;

    /**
     * The x-coordinate of the wall cursor, used to dynamically position yellow walls when current level is over.
     */
    public int wallX;

    /**
     * The y-coordinate of the wall cursor, used to dynamically position yellow walls when current level is over.
     */
    public int wallY;

    /**
     * A parameter used to track wall distance during dynamic wall movement.
     */
    public int track = 0;

    /**
     * Retrieves the current game time.
     *
     * @return The current game time in seconds.
     */
    public int getTime() {
        return time;
    }

    /**
     * Sets the game time to the specified value.
     *
     * @param time The new game time in seconds.
     */
    public void setTime(int time) {
        this.time = time;
    }

    /**
     * Retrieves the name associated with the timer.
     *
     * @return The name of the timer.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the frame count for time updates.
     *
     * @param frame The new frame count.
     */
    public void setFrame(int frame) {
        this.frame = frame;
    }

    /**
     * Constructs a Time object with default values for the timer and frame count.
     * The default position of the timer is set at coordinates (430, 64).
     */
    public Time (){
        this.time = 0;
        this.name = "Time";
        this.frame = 0;
        this.wallX = 0;
        this.wallY = 64;
        setX(430);
        setY(64);
    }

    /**
     * Updates the timer and dynamically moves yellow walls when current level is over.
     * The method converts time to number of score, updates yellow wall positions, and handles level completion.
     *
     * @param app The application context used to manage game state and wall updates.
     */
    public void tick(App app){
        if (app.start && !app.pause){
            if (app.board.markRecordTime){
                this.frame ++;
                if (frame == 4){
                    this.time --;
                    app.score.setScore(app.score.getScore() + 1);
                    this.frame = 0;
                    // Move walls based on the time parameter 't'
                    if (track < App.WIDTH){
                        //right
                        wallX = track;
                    } else if (track < 2 * App.WIDTH - 32){
                        //down
                        wallY = 96 + track - App.WIDTH;
                    } else if (track < 3 * App.WIDTH - 64){
                        //left
                        wallX = 3 * App.WIDTH - 96 - track;
                    } else {
                        //up
                        wallY = 4 * App.WIDTH - 64 - track;
                    }
                    app.board.wall1 = new Wall(4, app, wallX, wallY);
                    app.board.wall2 = new Wall(4, app, 2 * 272 - wallX, 2 * 336 -wallY);
                    track += 32;
                    if (track > 4 * App.WIDTH - 128) {
                        track = 0;
                    }
                }
                if (this.time == 0){
                    app.board.markRecordTime = false;
                    app.board.levelCompleted = true;
                    this.wallX = 0;
                    this.wallY = 64;
                    setFrame(0);
                    track = 0;
                }
                return;
            }
            if (this.time == 0){
                app.message.messageNum = 3;
                app.start = false;
            }
            this.frame ++;
            if (frame == App.FPS){
                this.time--;
                this.frame = 0;
            }
        }
    }

    /**
     * Draws the timer and displays the remaining time on the screen.
     *
     * @param app The application context used for drawing the timer.
     */
    public void draw(App app){
        app.background(192, 192, 192);
        app.fill(0,0,0);
        app.textSize(20);
        app.text(app.time.getName() + ":" + app.time.getTime(), app.time.getX(), app.time.getY());
    }
}
