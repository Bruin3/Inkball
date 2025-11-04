package inkball;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import processing.core.PApplet;
import processing.core.PImage;

import static org.junit.jupiter.api.Assertions.*;


public class TimedWallTest {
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
    public void testTick() {
        // test state < 0
        TimedWall timedWall = new TimedWall(app, 200, 200);
        timedWall.state = -1;
        timedWall.frame = 300;
        String image = timedWall.getSprite().toString();
        timedWall.tick(app);
        assertEquals(image, timedWall.getSprite().toString());
    }
}
