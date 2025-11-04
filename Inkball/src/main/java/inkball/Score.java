package inkball;

/**
 * The Score class represents the score in the Inkball game.
 * It extends the Coordinate class to include the score's name and value, as well as its position on the screen.
 * Additionally, it implements the Draw interface to provide a custom drawing behavior for the score.
 */
public class Score extends Coordinate implements Draw{

    /**
     * The current game score.
     */
    private double score;

    /**
     * The name associated with the score, typically displayed as "Score".
     */
    private String name;

    /**
     * Retrieves the current score.
     *
     * @return The current score as a double.
     */
    public double getScore() {
        return score;
    }

    /**
     * Sets the current score to the specified value.
     *
     * @param score The new score value.
     */
    public void setScore(double score) {
        this.score = score;
    }

    /**
     * Retrieves the name associated with the score.
     *
     * @return The name of the score.
     */
    public String getName() {
        return name;
    }

    /**
     * Constructs a Score object with an initial score of 0 and a name of "Score".
     * The score is displayed at coordinates (430, 32).
     */
    public Score (){
        this.score = 0;
        this.name = "Score";
        setX(430);
        setY(32);
    }

    /**
     * Draws the score on the application window.
     *
     * @param app The application context used to draw the score.
     */
    public void draw(App app){
        app.fill(0,0,0);
        app.textSize(20);
        app.text(app.score.getName() + ":" + app.score.getScore(), app.score.getX(), app.score.getY());
    }
}
