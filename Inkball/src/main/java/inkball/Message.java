package inkball;

/**
 * The Message class represents a message display in the Inkball game.
 * It extends the Coordinate class and includes functionality to display
 * different messages at a specific location on the screen.
 */
public class Message extends Coordinate implements Draw{

    /**
     * An array of message strings to be displayed.
     * These strings include various game status messages.
     */
    public String[] name;

    /**
     * The index of the current message to be displayed from the name array.
     */
    public int messageNum;

    /**
     * Constructs a Message object with default messages and coordinates.
     * The default messages include: "", "***paused***", "=== ENDED ===", and "=== TIME S UP ===".
     * The message is initially placed at coordinates (230, 40).
     */
    public Message(){
        name = new String[]{"", "***paused***", "=== ENDED ===", "=== TIME S UP ==="};
        messageNum = 0;
        setX(230);
        setY(40);
    }

    /**
     * Draws the current message on the application window.
     *
     * @param app The application context used to draw the message.
     */
    public void draw(App app){
        app.textSize(20);
        app.text(app.message.name[messageNum], app.message.getX(), app.message.getY());
    }
}
