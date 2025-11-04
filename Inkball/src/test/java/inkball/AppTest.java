package inkball;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import processing.core.PApplet;
import processing.event.KeyEvent;
import processing.event.MouseEvent;

import static org.junit.jupiter.api.Assertions.*;

public class AppTest {
    static App app;

    @BeforeAll
    public static void setUp() {
        app = new App(){};
        app.loop();
        PApplet.runSketch(new String[] {"inkball"}, app);
        app.delay(1000);
        app.noLoop();
    }

    @Test
    public void testSetup() {

        // Test if the app is correct setup
        app.setup();
        //assertTrue(App.FPS - 20 <= app.frameRate && App.FPS + 20 >= app.frameRate);
        assertNotNull(app.board);
        assertTrue(app.start);
        assertFalse(app.pause);
        assertEquals(app.currentLevel, 1);
        assertNotNull(app.json);
        assertNotNull(app.board.scoreIncreaseFromHoleCapture);
        assertNotNull(app.board.scoreDecreaseFromWrongHole);
        assertNotNull(app.levels);
        assertNotEquals(app.time.getTime(),0);
        assertEquals(app.lastLevelScore, 0);
        assertEquals(app.musics.size(), 5);
    }

    @Test
    public void testKeyPressed() {
        // test r pressed to restart the game when game over
        KeyEvent rPressEvent = new KeyEvent(null, 50, KeyEvent.PRESS, 0, 'r', 82);
        app.keyPressed(rPressEvent);
        assertFalse(app.board.levelCompleted);
        assertEquals(app.score.getScore(), app.lastLevelScore);
        assertTrue(app.start);
        assertFalse(app.pause);
        assertNotEquals(app.time.getTime(),0);
        assertEquals(app.message.messageNum, 0);

        // test space pressed to pause game
        KeyEvent spacePressEvent = new KeyEvent(null, 50, KeyEvent.PRESS, 0, ' ', 0);
        app.keyPressed(spacePressEvent);
        assertTrue(app.pause);
        assertEquals(app.message.messageNum, 1);

        // test the message if change
        app.keyPressed(spacePressEvent);
        assertEquals(app.message.messageNum, 0);

        // test the change if game over
        app.start = false;
        app.keyPressed(spacePressEvent);
        assertFalse(app.pause);

        // test the change of game over when press r
        app.message.messageNum = 2;
        app.keyPressed(rPressEvent);
        assertEquals(app.currentLevel, 1);

        // test the change of current level over when press r
        app.message.messageNum = 1;
        app.keyPressed(rPressEvent);
        assertEquals(app.score.getScore(), app.lastLevelScore);
    }

    @Test
    public void testMousePressed() {
        app.setup();
        app.currentLine = null;
        //Simulate left press mouse at (50, 70)
        MouseEvent leftMousePress = new MouseEvent(null, 50, MouseEvent.PRESS, 0, 50, 70, PApplet.LEFT, 1);

        // test line drawing
        app.mousePressed(leftMousePress);
        assertNotNull(app.currentLine);

        // test line drawing when game over
        app.currentLine = null;
        app.start = false;
        app.mousePressed(leftMousePress);
        assertNull(app.currentLine);

        // test line drawing when right mouse click
        leftMousePress = new MouseEvent(null, 50, MouseEvent.PRESS, 0, 50, 70, PApplet.RIGHT, 1);
        app.mousePressed(leftMousePress);
        assertNull(app.currentLine);

        // test line drawing when mouse position is out of board
        leftMousePress = new MouseEvent(null, 50, MouseEvent.PRESS, 0, 50, 50, PApplet.LEFT, 1);
        app.mousePressed(leftMousePress);
        assertNull(app.currentLine);
    }

    @Test
    public void testMouseDragged() {
        app.setup();
        //Simulate left drag mouse under bar
        MouseEvent leftMouseDrag = new MouseEvent(null, 50, MouseEvent.DRAG, 0, 100, 100, PApplet.LEFT, 1);

        //Simulate right drag mouse under bar
        MouseEvent rightMouseDrag = new MouseEvent(null, 50, MouseEvent.DRAG, 0, 100, 100, PApplet.RIGHT, 1);

        // Test no currentLine
        app.currentLine = null;
        app.mouseDragged(leftMouseDrag);

        app.currentLine = new Line();
        //Test game is not start
        app.start = false;
        app.mouseDragged(leftMouseDrag);
        assertEquals(app.currentLine.points.size(), 0);

        //Test left mouse dragged (100, 100)
        app.start = true;
        app.mouseDragged(leftMouseDrag);
        assertEquals(app.currentLine.points.size(), 1);

        //Test game is not start
        app.start = false;
        app.currentLine.addPoint(102, 102);
        app.board.lines.add(app.currentLine);
        app.mouseDragged(rightMouseDrag);
        assertEquals(app.board.lines.size(), 1);
        app.keyCode = App.CONTROL;
        app.mouseDragged(leftMouseDrag);

        //Test right mouse not dragged
        app.start = true;
        app.mouseX = 50;
        app.mouseY = 50;
        app.mouseDragged(rightMouseDrag);
        assertEquals(app.board.lines.size(), 1);
        app.mouseDragged(leftMouseDrag);

        //Test right mouse dragged
        app.mouseX = 101;
        app.mouseY = 101;
        app.mouseDragged(rightMouseDrag);
        assertEquals(app.board.lines.size(), 0);
        app.mouseDragged(leftMouseDrag);



        //Simulate left drag mouse above bar
        leftMouseDrag = new MouseEvent(null, 50, MouseEvent.DRAG, 0, 100, 50, PApplet.LEFT, 1);

        //Simulate right drag mouse above bar
        rightMouseDrag = new MouseEvent(null, 50, MouseEvent.DRAG, 0, 100, 50, PApplet.RIGHT, 1);

        // test mouse position above bar
        app.mouseDragged(leftMouseDrag);
        app.mouseDragged(rightMouseDrag);
    }

    @Test
    public void testDraw() {
        // test game over
        app.setup();
        app.board.levelCompleted = true;
        app.draw();
        assertFalse(app.board.levelCompleted);
    }

    @Test
    public void testDisplayLevel(){

        // test the level initial when level change
        app.board.balls = null;
        app.displayLevel();
        assertNotNull(app.board.balls);

        // test the change when game over
        app.currentLevel = app.levels.size() + 1;
        app.displayLevel();
        assertEquals(app.message.messageNum, 2);
        assertFalse(app.start);

    }

    @Test
    public void testMain(){
        String[] args = {};
        App.main(args);
    }
}
