package inkball;

import processing.core.PApplet;
import processing.data.JSONArray;
import processing.data.JSONObject;
import processing.event.KeyEvent;
import processing.event.MouseEvent;

import java.util.*;

/**
 * The App class serves as the main entry point for the Inkball game.
 * It extends Processing's PApplet class to handle the game loop, drawing, and user input.
 * The game includes features such as timed levels, score tracking, music, and interactive elements like player-drawn lines and walls.
 */
public class App extends PApplet {

    /**
     * Size of each cell in the game grid, in pixels.
     */
    public static final int CELLSIZE = 32; //8;

    /**
     * Height of each cell in the game grid, in pixels.
     */
    public static final int CELLHEIGHT = 32;

    /**
     * Height of the top bar in the game, in pixels.
     */
    public static final int TOPBAR = 64;

    /**
     * Width of the game window, in pixels.
     */
    public static int WIDTH = 576;

    /**
     * Height of the game window, including the board and top bar, in pixels.
     */
    public static int HEIGHT = 640;

    /**
     * Width of the game board, in number of cells.
     */
    public static final int BOARD_WIDTH = 18;

    /**
     * Height of the game board, in number of cells.
     */
    public static final int BOARD_HEIGHT = 18;


    /**
     * Frames per second (FPS) of the game.
     */
    public static final int FPS = 60;

    /**
     * Path to the configuration file for the game.
     */
    public String configPath;

    /**
     * Boolean indicating whether the game has started.
     */
    public boolean start;

    /**
     * Boolean indicating whether the game is paused.
     */
    public boolean pause;

    /**
     * Time object that tracks and displays the current game time.
     */
    public Time time;

    /**
     * Score object that tracks and displays the current game score.
     */
    public Score score;

    /**
     * JSONObject that holds the data from the configuration file (config.json).
     */
    public JSONObject json;

    /**
     * JSONArray that holds level data from the configuration file (config.json).
     */
    public JSONArray levels;

    /**
     * Integer representing the current game level.
     */
    public int currentLevel;

    /**
     * Board object that represents the game board and display various function in the game.
     */
    public Board board;

    /**
     * Line object that represents the currently drawn line by the player.
     */
    public Line currentLine;

    /**
     * Message object that displays game messages, such as pause, game over or time run out.
     */
    public Message message;

    /**
     * Double representing the score from the last completed level.
     */
    public double lastLevelScore;

    /**
     * Used hashmap to store various musics such as background music, crash music and so on in the game.
     */
    public HashMap<String, Music> musics;

    /**
     * Constructor for the App class.
     * Initializes the game components such as configuration, time, score, music, and messages.
     */
    public App() {
        this.configPath = "config.json";
        this.time = new Time();
        this.score = new Score();
        this.currentLine = null;
        this.message = new Message();
        musics = new HashMap<>();
    }

    /**
     * Initialise the setting of the window size.
     */
	@Override
    public void settings() {
        size(WIDTH, HEIGHT);
    }

    /**
     * Loads game resources such as images, initializes game elements such as the player and board.
     * It also sets up the level time and music playback.
     */
	@Override
    public void setup() {
        frameRate(FPS);
        this.board = new Board(this);
        start = true;
        pause = false;
        currentLevel = 1;
        json = loadJSONObject(configPath);
        board.setScoreIncreaseFromHoleCapture(json.getJSONObject("score_increase_from_hole_capture"));
        board.setScoreDecreaseFromWrongHole(json.getJSONObject("score_decrease_from_wrong_hole"));
        levels = json.getJSONArray("levels");
        time.setTime(levels.getJSONObject(currentLevel - 1).getInt("time"));
        board.levelInitial(levels.getJSONObject(currentLevel - 1), this);
        lastLevelScore = 0;
        musics.put("backgroundMusic", new Music("src/main/resources/inkball/BackgroundMusic.wav"));
        musics.put("crashMusic", new Music("src/main/resources/inkball/Crash.wav"));
        musics.put("ballSpawnerMusic", new Music("src/main/resources/inkball/Spawner.wav"));
        musics.put("failHoleMusic", new Music("src/main/resources/inkball/FailHole.wav"));
        musics.put("rightHoleMusic", new Music("src/main/resources/inkball/BallInHole.wav"));
        musics.get("backgroundMusic").loop();
    }

    /**
     * Receive key pressed signal from the keyboard.
     * Press r to restart current level.
     * Press space to pause or resume game.
     *
     * @param event The key event.
     */
	@Override
    public void keyPressed(KeyEvent event){
        //press r to restart game
        if (event.getKey() == 'r') {
            //Back to the first level
            musics.get("backgroundMusic").startMusic();
            if (message.messageNum == 2){
                currentLevel = 1;
                lastLevelScore = 0;
                score.setScore(0);
                displayLevel();
            } else {
                displayLevel();
                score.setScore(lastLevelScore);
            }
            time.setTime(levels.getJSONObject(currentLevel - 1).getInt("time"));
            start = true;
            pause = false;
            message.messageNum = 0;
        }
        //press space to pause game
        if (event.getKey() == ' ' && start) {
            pause = !pause;
            if (message.messageNum == 1){
                musics.get("backgroundMusic").startMusic();
                message.messageNum = 0;
            }else {
                musics.get("backgroundMusic").stopMusic();
                message.messageNum = 1;
            }
        }
    }

    /**
     * Handles mouse press events to allow the player to draw lines in the game.
     *
     * @param e The mouse event.
     */
    @Override
    public void mousePressed(MouseEvent e) {
        // create a new player-drawn line object
        if (e.getY() >= App.TOPBAR){
            if (e.getButton() == LEFT && start) {
                // Left mouse button down to create a new line
                currentLine = new Line();
                currentLine.addPoint(mouseX, mouseY);
                board.lines.add(currentLine);  // Adds a line to the line list
            }
        }
    }

    /**
     * Handles mouse dragging to add points to the drawn line or remove the line.
     *
     * @param e The mouse event.
     */
	@Override
    public void mouseDragged(MouseEvent e) {
        // add line segments to player-drawn line object if left mouse button is held
        if (e.getButton() == LEFT && currentLine != null && start && e.getY() >= App.TOPBAR) {
            // Left drag to add a new point to the line
            currentLine.addPoint(e.getX(), e.getY());
        }
		// remove player-drawn line object if right mouse button is held or left mouse plus control are held
		// and mouse position collides with the line
        if ((e.getButton() == RIGHT || (e.getButton() == LEFT && keyCode == CONTROL)) && start) {
            // Right drag to delete the colliding lines
            for (int i = board.lines.size() - 1; i >= 0; i--) {
                if (board.lines.get(i).isMouseCrash(mouseX, mouseY)) {
                    board.lines.remove(i);  // delete line
                    break;
                }
            }
        }
    }

    /**
     * Draws the current frame of the game, including the board, score, and any game messages.
     */
	@Override
    public void draw() {

        //----------------------------------
        //display Board for current level:
        //----------------------------------
        if (board.levelCompleted){
            lastLevelScore = score.getScore();
            currentLevel++;
            displayLevel();
            board.levelCompleted = false;
        }
        this.time.draw(this);
        this.time.tick(this);
        this.board.draw(this);
        stroke(192, 192, 192);
        fill(192, 192, 192);
        rect(167, 10, 24, 44);

        //----------------------------------
        //display score
        //----------------------------------
        this.score.draw(this);

		//----------------------------------
        //----------------------------------
		//display game end message
        message.draw(this);
    }

    /**
     * Loads and displays the current level.
     */
    public void displayLevel() {
        if (levels.size() >= currentLevel){
            this.board = new Board(this);
            board.setScoreIncreaseFromHoleCapture(json.getJSONObject("score_increase_from_hole_capture"));
            board.setScoreDecreaseFromWrongHole(json.getJSONObject("score_decrease_from_wrong_hole"));
            board.levelInitial(levels.getJSONObject(currentLevel - 1), this);
            time.setTime(levels.getJSONObject(currentLevel - 1).getInt("time"));
        } else {
            message.messageNum = 2;
            start = false;
        }
    }

    /**
     * The main method to start the game.
     *
     * @param args The command-line arguments.
     */
    public static void main(String[] args) {
        PApplet.main("inkball.App");
    }

}
