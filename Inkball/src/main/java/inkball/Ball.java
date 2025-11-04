package inkball;

import processing.core.PVector;

import java.util.Random;

/**
 * The Ball class represents a ball in the Inkball game.
 * It extends the ImgCoordinate class to include properties like movement, speed, and shrinkage.
 * The ball can move, crash into objects, and shrink when it is attracted to a hole.
 */
public class Ball extends ImgCoordinate{

    /**
     * Whether the ball is moving on the board.
     */
    private boolean move;

    /**
     * Speed of the ball along the x-axis.
     */
    private float xSpeed;

    /**
     * Speed of the ball along the y-axis.
     */
    private float ySpeed;

    /**
     * Shrink percentage of the ball when attracted to a hole.
     */
    private float shrink;

    /**
     * Radius of the ball.
     */
    private float radius;

    /**
     * x-coordinate of the ball's center.
     */
    private float centerX;

    /**
     * y-coordinate of the ball's center.
     */
    private float centerY;

    /**
     * Frame counter for handling left movement of the ball when a ball spawned.
     */
    public float frame;

    /**
     * Constructs a Ball object with a specified color and position.
     * The ball is initialized with random speed values for both x and y axes.
     *
     * @param color The color of the ball.
     * @param app The application context used to load the ball's sprite.
     * @param x The x-coordinate of the ball's position.
     * @param y The y-coordinate of the ball's position.
     */
    public Ball(int color, App app, float x, float y){
        setColor(color);
        setSprite(app.loadImage("src/main/resources/inkball/ball" + getColor() + ".png"));
        setX(x);
        setY(y);
        this.radius = 12;
        this.centerX = getX() + radius;
        this.centerY = getY() + radius;
        this.move = false;
        Random random = new Random();
        xSpeed = random.nextBoolean() ? 1 : -1;
        ySpeed = random.nextBoolean() ? 1 : -1;
        this.shrink = 1;
        this.frame = 0;
    }

    public float getRadius() {
        return radius;
    }

    public float getCenterX() {
        return centerX;
    }

    public void setCenterX(float centerX) {
        this.centerX = centerX;
    }

    public float getCenterY() {
        return centerY;
    }

    public void setCenterY(float centerY) {
        this.centerY = centerY;
    }

    public float getShrink() {
        return shrink;
    }

    public void setShrink(float shrink) {
        this.shrink = shrink;
    }

    public void setColor(int color, App app){
        this.color = color;
        this.sprite = app.loadImage("src/main/resources/inkball/ball" + getColor() + ".png");
    }

    public void setMove(boolean move) {
        this.move = move;
    }

    public boolean getMove() {
        return move;
    }

    public float getxSpeed() {
        return xSpeed;
    }

    public void setxSpeed(float xSpeed) {
        if (xSpeed >= 0) {
            this.xSpeed = Math.min(xSpeed, 20);
        } else {
            this.xSpeed = Math.max(xSpeed, -20);
        }
    }

    public float getySpeed() {
        return ySpeed;
    }

    public void setySpeed(float ySpeed) {
        if (ySpeed >= 0) {
            this.ySpeed = Math.min(ySpeed, 20);
        } else {
            this.ySpeed = Math.max(ySpeed, -20);
        }
    }

    public void setX(float x) {
        this.x = x;
        setCenterX(x + radius);
    }

    public void setY(float y) {
        this.y = y;
        setCenterY(y + radius);
    }

    /**
     * Reflects the ball's speed based on a collision with a line, wall or game border.
     * The direction of the ball is adjusted based on the normal vector of the collision surface.
     *
     * @param i The x-component of the normal vector.
     * @param j The y-component of the normal vector.
     */
    public void crash(double i, double j){
        double x = Math.sqrt(i * i + j * j);
        i /= x;
        j /= x;
        // Computed dot product
        double dotProduct = i * getxSpeed() + j * getySpeed();
        // Computed reflection vector
        setxSpeed((float) (getxSpeed() - 2 * dotProduct * i));
        setySpeed((float) (getySpeed() - 2 * dotProduct * j));
    }

    /**
     * Updates the position and state of the ball on each game tick.
     * Handles movement, crash detection with lines, borders, walls, and attraction to holes.
     *
     * @param app The application context.
     */
    public void tick(App app){
        if (!app.pause && app.start && frame > 0){
            //left move
            setX(getX() - 1);
            frame --;
        }
        if (move && !app.pause && app.start){

            //line crash detection
            if (app.board.detectLineCrash(getX() + getxSpeed(), getY() + getySpeed())){
                app.musics.get("crashMusic").startMusic();
                PVector[] v = app.board.returnLineVector(getX() + getxSpeed(), getY() + getySpeed());
                if (getxSpeed() * v[0].x + getySpeed() * v[0].y <= 0){
                    if (getxSpeed() * v[0].x + getySpeed() * v[0].y == 0){
                        setxSpeed(-1 * getxSpeed());
                        setySpeed(-1 * getySpeed());
                    }else {
                        crash(v[0].x, v[0].y);
                    }
                }else {
                    crash(v[1].x, v[1].y);
                }
                return;
            }

            //border crash detection
            if (borderCrashDetection()){
                app.musics.get("crashMusic").startMusic();
                return;
            }

            //wall edge crash detection
            app.board.detectWallEdgeCrashAndChange(this, app);

            //wall vertex crash detection
            if (app.board.detectWallVertexCrash(this, app)){
                //Determine which direction the vertex is in, that is, determine the normal vector v
                PVector v = app.board.returnVertexVector(this);
                crash(v.x, v.y);
                app.musics.get("crashMusic").startMusic();
                return;
            }

            //crash hole detection
            if (app.board.detectHoleAttracted(getX() + getxSpeed(), getY() + getySpeed())){
                setX(getX() + getxSpeed());
                setY(getY() + getySpeed());
                PVector f = app.board.returnAttractedVector(getX(), getY());
                app.board.ballAttractedChange(this, app);
                setxSpeed(getxSpeed() + f.x);
                setySpeed(getySpeed() + f.y);
                return;
            }

            //no crash detected
            setX(getX() + getxSpeed());
            setY(getY() + getySpeed());
        }
    }

    /**
     * Detects if the ball has crashed into the borders of the game board.
     *
     * @return True if a border crash is detected, false otherwise.
     */
    public boolean borderCrashDetection() {
        boolean b = false;//record border crash
        if (getxSpeed() > 0){
            if (getX() + getxSpeed() + 2 * getRadius() >= 576){
                setxSpeed(-1 * getxSpeed());
                b = true;
            }
        } else {
            if (getX() + getxSpeed() <= 0){
                setxSpeed(-1 * getxSpeed());
                b = true;
            }
        }
        if (getySpeed() > 0){
            if (getY() + 2 * getRadius() + getySpeed() >= 640){
                setySpeed(-1 * getySpeed());
                b = true;
            }
        } else {
            if (getY() + getySpeed() <= 64){
                setySpeed(-1 * getySpeed());
                b = true;
            }
        }
        return b;
    }

    /**
     * Moves the ball of the top bar to the left when a ball spawned.
     */
    public void leftMove(){
        this.frame += 30;
    }

    /**
     * Draws the ball on the game screen, adjusting for shrinkage when attracted to a hole.
     *
     * @param app The application context.
     */
    public void draw(App app){
        app.image(getSprite(), 12 * (1 - getShrink()) + getX(), 12 * (1 - getShrink()) + getY(), 24 * getShrink(), 24 * getShrink());
    }

}
