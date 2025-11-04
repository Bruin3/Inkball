package inkball;

/**
 * The Tile class represents a single tile in the Inkball game.
 * It extends the ImgCoordinate class, allowing it to have an image (sprite) and a position on the game board.
 */
public class Tile extends ImgCoordinate{

    /**
     * Constructs a Tile object at the specified coordinates and loads the tile's sprite (image).
     *
     * @param app The application context used to load the tile's sprite.
     * @param x The x-coordinate of the tile.
     * @param y The y-coordinate of the tile.
     */
    public Tile(App app, float x, float y){
        setSprite(app.loadImage("src/main/resources/inkball/tile.png"));
        setX(x);
        setY(y);
    }
}
