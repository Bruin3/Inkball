package inkball;

/**
 * The Spawner class represents an entry point in the Inkball game where balls can be spawned.
 * It extends the ImgCoordinate class, allowing it to have a position and a sprite (image).
 */
public class Spawner extends ImgCoordinate{

    /**
     * Constructs a Spawner object at the specified coordinates and loads the spawner's sprite.
     *
     * @param app The application context used to load the spawner's sprite (image).
     * @param x The x-coordinate of the spawner.
     * @param y The y-coordinate of the spawner.
     */
    public Spawner(App app, float x, float y){
        setSprite(app.loadImage("src/main/resources/inkball/entrypoint.png"));
        setX(x);
        setY(y);
    }
}
