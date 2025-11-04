package inkball;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import processing.core.PApplet;
import processing.core.PVector;

import static org.junit.jupiter.api.Assertions.*;

public class BallTest {
    static App app;

    @BeforeAll
    public static void setup() {
        app = new App();
        app.loop();
        PApplet.runSketch(new String[]{"App"}, app);
        app.delay(1000);
    }

    @Test
    public void testCrash(){
        Ball ball = new Ball(1, app, 200, 200);
        ball.setxSpeed(1);
        ball.setySpeed(1);
        // test the calculation of the vector
        ball.crash(1,1);
        assertEquals(ball.getxSpeed(), -1);
    }

    @Test
    public void testTick(){
        // test ball left
        app.pause =false;
        app.board.balls.get(1).frame = 30;
        app.board.balls.get(1).tick(app);

        // test pause
        app.pause = true;
        app.board.balls.get(1).tick(app);

        // test start
        app.start = false;
        app.board.balls.get(1).tick(app);
        app.pause = false;
        app.board.balls.get(1).tick(app);

        // test line crash
        app.start = true;
        app.pause = false;
        Ball ball = new Ball(1, app, 200, 200);
        ball.setMove(true);
        ball.setxSpeed(1);
        ball.setySpeed(1);
        app.board = new Board(app){
            public boolean detectLineCrash(float x, float y) {
                return true;
            }
            public PVector[] returnLineVector(float x, float y){
                return new PVector[]{new PVector(1, 1), new PVector(1, 1)};
            }
        };
        ball.tick(app);
        assertEquals(ball.getxSpeed(), -1);
        ball.setxSpeed(1);
        ball.setySpeed(1);
        app.board = new Board(app){
            public boolean detectLineCrash(float x, float y) {
                return true;
            }
            public PVector[] returnLineVector(float x, float y){
                return new PVector[]{new PVector(-1, 1), new PVector(1, 1)};
            }
        };
        ball.tick(app);
        assertEquals(ball.getxSpeed(), -1);
        ball.setxSpeed(1);
        ball.setySpeed(1);
        app.board = new Board(app){
            public boolean detectLineCrash(float x, float y) {
                return true;
            }
            public PVector[] returnLineVector(float x, float y){
                return new PVector[]{new PVector(-1, -1), new PVector(1, 1)};
            }
        };
        ball.tick(app);
        assertEquals(ball.getxSpeed(), -1);

        //test border crash detection
        app.board = new Board(app){
            public boolean detectLineCrash(float x, float y) {
                return false;
            }
        };
        app.start = true;
        app.pause = false;
        Ball ball1 = new Ball(1, app, 0, 0){
            public boolean borderCrashDetection() {
                return true;
            }
        };
        ball1.setMove(true);
        ball1.setxSpeed(1);
        ball1.setySpeed(1);
        ball1.tick(app);

        // test vertex crash
        app.board = new Board(app){
            public boolean detectLineCrash(float x, float y) {
                return false;
            }
            public boolean detectWallVertexCrash(Ball ball, App app){
                return true;
            }
        };
        Ball ball2 = new Ball(1, app, 0, 0){
            public boolean borderCrashDetection() {
                return false;
            }
        };
        ball2.setMove(true);
        ball2.setxSpeed(1);
        ball2.setySpeed(1);
        ball2.tick(app);

        // test hole detection
        app.board = new Board(app){
            public boolean detectLineCrash(float x, float y) {
                return false;
            }
            public boolean detectWallVertexCrash(Ball ball, App app){
                return false;
            }
            public boolean detectHoleAttracted(float x, float y){
                return true;
            }
        };
        Ball ball3 = new Ball(1, app, 0, 0){
            public boolean borderCrashDetection() {
                return false;
            }
        };
        ball3.setMove(true);
        ball3.setxSpeed(1);
        ball3.setySpeed(1);
        ball3.tick(app);


    }

    @Test
    public void testBorderCrashDetection(){
        //test right border
        Ball ball = new Ball(1, app, 650, 200);
        ball.setxSpeed(1);
        assertTrue(ball.borderCrashDetection());

        //test left border
        ball.setxSpeed(-1);
        ball.setX(-20);
        assertTrue(ball.borderCrashDetection());

        //test up border
        ball.setySpeed(-1);
        ball.setX(200);
        ball.setY(-20);
        assertTrue(ball.borderCrashDetection());

        //test down border
        ball.setySpeed(1);
        ball.setX(200);
        ball.setY(700);
        assertTrue(ball.borderCrashDetection());

    }

    @Test
    public void testLeftMove(){
        Ball ball = new Ball(1, app, 200, 200);
        ball.leftMove();
        assertEquals(ball.frame, 30);
    }
}
