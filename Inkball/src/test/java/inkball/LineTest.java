package inkball;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import processing.core.PApplet;

import static org.junit.jupiter.api.Assertions.*;

public class LineTest {
    static App app;

    @BeforeAll
    public static void setup() {
        app = new App();
        app.loop();
        PApplet.runSketch(new String[]{"App"}, app);
        app.delay(1000);
    }

    @Test
    public void testAddPoint() {
        // test add point
        Line line = new Line();
        line.addPoint(0, 0);
        assertEquals(1, line.points.size());
    }

    @Test
    public void testIsBallCrash() {
        // test ball crash
        Line line = new Line(){
            public boolean isCrash(float x, float y, float d){
                return true;
            }
        };
        assertTrue(line.isBallCrash(0,0));
    }

    @Test
    public void testIsMouseCrash() {
        //test mouse crash
        Line line = new Line(){
            public boolean isCrash(float x, float y, float d){
                return true;
            }
        };
        assertTrue(line.isMouseCrash(0,0));
    }

    @Test
    public void testIsCrash() {
        //test crash
        Line line = new Line();
        line.addPoint(0, 0);
        line.addPoint(2, 2);
        assertTrue(line.isCrash(1,1, 100));
    }

    @Test
    public void testReturnLineVector() {
        // test the null normal vectors of a line segment
        Line line = new Line();
        line.addPoint(0, 0);
        line.addPoint(2, 2);
        assertNull(line.returnLineVector(100,100));
        assertNull(line.returnLineVector(40,100));
        assertNull(line.returnLineVector(0,0));

        // test the normal vectors of a line segment
        assertNotNull(line.returnLineVector(1,1));
    }
}
