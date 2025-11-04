package inkball;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import processing.core.PApplet;

import static org.junit.jupiter.api.Assertions.*;


public class TimeTest {
    static App app;

    @BeforeAll
    public static void setup() {
        app = new App();
        app.loop();
        PApplet.runSketch(new String[]{"App"}, app);
        app.delay(1000);
    }

    @Test
    public void testTick() {
        //test record mark time
        app.pause = true;
        app.start = false;
        app.time.tick(app);
        app.pause = false;
        app.start = true;
        app.time.setTime(0);
        app.time.tick(app);
        app.board.markRecordTime = true;
        app.time.setTime(100);
        app.start = true;
        app.time.tick(app);
        app.time.setFrame(3);
        app.time.tick(app);
        for (int i = 0; i < 4; i++) {
            app.time.setFrame(3);
            app.time.track = 300 + i * 640;
            app.time.tick(app);
        }
        app.time.setTime(0);
        app.time.tick(app);
    }
}
