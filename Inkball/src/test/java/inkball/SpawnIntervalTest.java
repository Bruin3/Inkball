package inkball;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import processing.core.PApplet;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;


public class SpawnIntervalTest {
    static App app;

    @BeforeAll
    public static void setup() {
        app = new App();
        app.loop();
        PApplet.runSketch(new String[]{"App"}, app);
        app.delay(1000);
    }

    @Test
    public void testSetTime() {
        app.board.spawnInterval.setTime(100);
        assertEquals(100, app.board.spawnInterval.getTime());
    }

    @Test
    public void testSetFrame(){
        app.board.spawnInterval.setFrame(100);
        assertEquals(100, app.board.spawnInterval.getFrame());
    }

    @Test
    public void testTick(){
        // test the spawnInterval change
        app.board.spawnInterval.setFrame(5);
        app.board.spawnInterval.setTime(-1);
        app.board.spawnInterval.tick(app);
        assertEquals(0, app.board.spawnInterval.getFrame());
        app.pause = true;
        app.board.spawnInterval.tick(app);
        app.start = false;
        app.board.spawnInterval.tick(app);


    }
}
