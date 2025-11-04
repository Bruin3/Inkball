package inkball;

import processing.core.PImage;

/**
 * This class extends the Coordinate class to include additional properties for images.
 * It adds functionality to store and manipulate the color and sprite (image) associated with a coordinate.
 * Additionally, it implements the Draw interface to provide a custom drawing behavior for the score.
 */
public class ImgCoordinate extends Coordinate implements Draw{

    /**
     * The color of the image.
     */
    public int color;

    /**
     * The sprite (image) associated with this coordinate.
     */
    public PImage sprite;

    /**
     * Gets the color of this image.
     *
     * @return The current color of the image.
     */
    public int getColor() {
        return color;
    }

    /**
     * Sets the color of this image.
     *
     * @param color The new color to set for this image.
     */
    public void setColor(int color) {
        this.color = color;
    }

    /**
     * Gets the sprite (image) associated with this coordinate.
     *
     * @return The current sprite of the coordinate.
     */
    public PImage getSprite() {
        return sprite;
    }

    /**
     * Sets the sprite (image) for this coordinate.
     *
     * @param sprite The new sprite (image) to set for this coordinate.
     */
    public void setSprite(PImage sprite) {
        this.sprite = sprite;
    }

    /**
     * Draws the sprite at the coordinate's position.
     *
     * @param app The application context used for drawing the image.
     */
    public void draw(App app){
        app.image(this.sprite, getX(), getY());
    }
}
