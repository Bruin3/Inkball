package inkball;

/**
 * This class represents a hole in the Inkball game.
 * It extends ImgCoordinate and includes properties such as coordinate, color and sprite.
 * The hole is responsible for attracting balls in the game based on their proximity.
 */
public class Hole extends ImgCoordinate{
    /**
     * Constructs a Hole object with a specified color and coordinates in the specified application context.
     *
     * @param color The color of the hole.
     * @param app The application context used to load the image and handle rendering.
     * @param x The x-coordinate of the hole.
     * @param y The y-coordinate of the hole.
     */
    public Hole(int color, App app, float x, float y){
        setColor(color);
        setSprite(app.loadImage("src/main/resources/inkball/hole" + getColor() + ".png"));
        setX(x);
        setY(y);
    }

    /**
     * Determines whether a ball with coordinate (x, y) is close enough to be attracted to the hole.
     *
     * @param x The x-coordinate of the ball.
     * @param y The y-coordinate of the ball.
     * @return true if the ball is within attraction range, false otherwise.
     */
    public boolean isHoleAttracted(float x, float y){
        return App.dist(x + 12, y + 12, getX() + 32, getY() + 32) <= 32;
    }
}
