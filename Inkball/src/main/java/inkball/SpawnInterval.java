package inkball;

import java.util.Random;

/**
 * The SpawnInterval class manages the timing and intervals for spawning balls in the Inkball game.
 * It tracks the spawn interval, the time remaining, and the game frames to regulate the spawn rate of balls.
 * Additionally, it implements the Draw interface to provide a custom drawing behavior for the score.
 */
public class SpawnInterval extends Coordinate implements Draw{

    /**
     * The time interval between ball spawns.
     */
    private float spawnInterval;

    /**
     * The current remaining time until the next spawn.
     */
    private float time;//time

    /**
     * The current frame count used to track when to spawn the next ball.
     */
    private int frame;//record frame

    /**
     * Retrieves the current remaining time until the next spawn.
     *
     * @return The remaining spawn time as a float.
     */
    public float getTime() {
        return time;
    }

    /**
     * Sets the remaining time until the next spawn.
     *
     * @param time The new spawn time to set.
     */
    public void setTime(float time) {
        this.time = time;
    }

    /**
     * Sets the spawn interval and initializes the time with the new interval value.
     *
     * @param spawnInterval The new spawn interval to set.
     */
    public void setSpawnInterval(float spawnInterval) {
        this.spawnInterval = spawnInterval;
        time = spawnInterval;
    }

    /**
     * Sets the current frame count.
     *
     * @param frame The new frame count to set.
     */
    public void setFrame(int frame) {
        this.frame = frame;
    }

    /**
     * Get the current frame count.
     *
     */
    public int getFrame() {
        return frame;
    }

    /**
     * Constructs a SpawnInterval object with default values for spawn interval, time, and frame.
     * The default position of the spawn interval indicator is set to coordinates (195, 42).
     */
    public SpawnInterval (){
        this.spawnInterval = 0;
        this.time = 0;
        this.frame = 0;
        setX(195);
        setY(42);
    }

    /**
     * Ticks the spawn interval timer and triggers ball spawning based on the game's state and the number of balls on the board.
     * This method checks the frame rate and determines if new balls should be spawned, updating the spawn interval and triggering ball spawning in a random spawner.
     *
     * @param app The application context of the game, used to manage game state and ball spawning.
     */
    public void tick(App app){
        if (app.start && !app.pause){
            this.frame ++;
            if (frame == App.FPS / 10){
                if (app.board.balls.size() >= app.board.boardBalls){
                    this.time = (float) (this.time - 0.1);
                }
                if (this.time < 0 && app.board.boardBalls < app.board.balls.size()){
                    this.time = (float) (this.spawnInterval - 0.1);
                    //app.board.balls.size();
                    for (int i = 0; i < app.board.spawners.size(); i++) {
                        Random random = new Random();
                        if (random.nextBoolean() || i == app.board.spawners.size() - 1) {
                            app.board.balls.get(app.board.boardBalls).setX(app.board.spawners.get(i).y * 32);
                            app.board.balls.get(app.board.boardBalls).setY(app.board.spawners.get(i).x * 32 + 64);
                            app.board.balls.get(app.board.boardBalls).setMove(true);
                            app.board.boardBalls++;
                            app.musics.get("ballSpawnerMusic").startMusic();
                            for (int j = app.board.boardBalls; j < app.board.balls.size(); j++) {
                                app.board.balls.get(j).leftMove();
                            }
                            break;
                        }
                    }
                }
                this.frame = 0;
            }
        }
    }

    /**
     * Draws the remaining time until the next spawn on the game screen.
     * The spawn timer is displayed if there are still balls left to spawn.
     *
     * @param app The application context used for drawing the spawn timer.
     */
    public void draw(App app){
        if (app.board.boardBalls < app.board.balls.size()){
            app.textSize(20);
            app.text(App.nf(app.board.spawnInterval.getTime(), 0, 1), app.board.spawnInterval.getX(), app.board.spawnInterval.getY());
        }
    }
}
