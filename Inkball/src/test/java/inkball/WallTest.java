package inkball;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import processing.core.PApplet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class WallTest {
    static App app;
    static Wall wall;

    @BeforeAll
    public static void setUp() {
        app = new App(){};
        app.loop();
        PApplet.runSketch(new String[] {"inkball"}, app);
        app.delay(1000);
        wall = new Wall(0, app, 0, 0);
        app.noLoop();
    }

    @Test
    public void testCrashWall() {
        // test ball crashes grey wall
        wall.setSprite(null);
        wall.crashWall(app, 1);
        assertEquals (wall.getCrashTimes(), 1);
        assertNotNull (wall.getSprite());

        // test the collision between a wall of the same color and a ball
        wall.setColor(1);
        wall.crashWall(app, 2);
        assertEquals (wall.getCrashTimes(), 1);

        // test second wall crashed
        wall.setColor(1);
        wall.setSprite(null);
        wall.crashWall(app, 1);
        assertEquals (wall.getCrashTimes(), 2);
        assertNotNull (wall.getSprite());

        // test third wall crashed
        wall.setSprite(null);
        wall.crashWall(app, 1);
        assertEquals (wall.getCrashTimes(), 3);
        assertNotNull (wall.getSprite());
    }
}
