package inkball;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import processing.core.PApplet;
import processing.core.PVector;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class BoardTest {
    static App app;

    @BeforeAll
    public static void setup() {
        app = new App();
        app.loop();
        PApplet.runSketch(new String[]{"App"}, app);
        app.delay(1000);
        app.noLoop();
    }

    @Test
    public void testBoard() {
        // test board set up
        assertNotNull(app.board.bricks);
    }

    @Test
    public void testSetScoreIncreaseFromHoleCapture() {
        // test the score configuration
        assertNotEquals(app.board.scoreIncreaseFromHoleCapture.size(), 0);
    }

    @Test
    public void testSetScoreDecreaseFromWrongHole() {
        // test the score configuration
        assertNotEquals(app.board.scoreDecreaseFromWrongHole.size(), 0);
    }

    @Test
    public void testLevelInitial(){
        // test the level if correctly initial
        app.board.levelInitial(app.levels.getJSONObject(app.currentLevel - 1), app);
        assertNotNull(app.board.balls);}

    @Test
    public void testReturnColor() {
        // test right color
        assertEquals(app.board.returnNumColor("grey"), 0);
        assertEquals(app.board.returnColor(0), "grey");
        assertEquals(app.board.returnColor(1), "orange");
        assertEquals(app.board.returnColor(2), "blue");
        assertEquals(app.board.returnColor(3), "green");
        assertEquals(app.board.returnColor(4), "yellow");

        // test wrong color
        assertEquals(app.board.returnNumColor("asdasd"), 0);
        assertEquals(app.board.returnColor(7), "grey");
    }

    @Test
    public void testSetBricks() {

        // test char X
        app.board.bricks[0][0] = new Tile(app, 0, 64);
        char[] l = {'X'};
        app.board.setBricks(0, 0, l, app);
        assertFalse(app.board.bricks[0][0] instanceof Tile);
        // test char 1
        app.board.bricks[0][0] = new Tile(app, 0, 64);
        char[] l1 = {'1'};
        app.board.setBricks(0, 0, l1, app);
        assertFalse(app.board.bricks[0][0] instanceof Tile);
        // test char 2
        app.board.bricks[0][0] = new Tile(app, 0, 64);
        char[] l2 = {'2'};
        app.board.setBricks(0, 0, l2, app);
        assertFalse(app.board.bricks[0][0] instanceof Tile);
        // test char 3
        app.board.bricks[0][0] = new Tile(app, 0, 64);
        char[] l3 = {'3'};
        app.board.setBricks(0, 0, l3, app);
        assertFalse(app.board.bricks[0][0] instanceof Tile);
        // test char 4
        app.board.bricks[0][0] = new Tile(app, 0, 64);
        char[] l4 = {'4'};
        app.board.setBricks(0, 0, l4, app);
        assertFalse(app.board.bricks[0][0] instanceof Tile);
        // test char S
        app.board.bricks[0][0] = new Tile(app, 0, 64);
        char[] l5 = {'S'};
        app.board.setBricks(0, 0, l5, app);
        assertFalse(app.board.bricks[0][0] instanceof Tile);
        // test char T
        app.board.bricks[0][0] = new Tile(app, 0, 64);
        char[] l10 = {'T'};
        app.board.setBricks(0, 0, l10, app);
        assertFalse(app.board.bricks[0][0] instanceof Tile);
        // test char H,0
        app.board.bricks[0][0] = new Tile(app, 0, 64);
        char[] l6 = {'H','0'};
        app.board.setBricks(0, 0, l6, app);
        assertFalse(app.board.bricks[0][0] instanceof Tile);

        // test char H,7
        char[] l7 = {'H', '7'};
        app.board.setBricks(1, 0, l7, app);
        char[] l8 = {'H', '0' - 1};
        app.board.setBricks(1, 0, l8, app);

        // test char B,0
        app.board.boardBalls = 0;
        char[] l9 = {'B', '0'};
        app.board.setBricks(0, 0, l9, app);
        assertEquals(app.board.boardBalls, 1);
        // test char B,7
        char[] l11 = {'B', '7'};
        app.board.setBricks(1, 0, l11, app);
        char[] l12 = {'B', '0' - 1};
        app.board.setBricks(1, 0, l12, app);

    }

    @Test
    public void testDetectWallVertexCrash(){
        //test no crash
        Ball ball = new Ball(0, app, 40, 120);
        ball.setxSpeed(-1);
        ball.setySpeed(-1);
        assertFalse(app.board.detectWallVertexCrash(ball, app));

        //test crash grey wall
        ball.setX(30);
        ball.setY(92);
        assertTrue(app.board.detectWallVertexCrash(ball, app));

        //test crash other wall
        ball.setX(308);
        assertTrue(app.board.detectWallVertexCrash(ball, app));

    }

    @Test
    public void testReturnVertexVector(){
        // test the normal vector of the vertex by ball
        Ball ball = new Ball(0, app, 31, 95);
        ball.setxSpeed(1);
        ball.setySpeed(1);
        PVector v = app.board.returnVertexVector(ball);
        assertEquals(v.x, 12);
        assertEquals(v.y, 12);
    }

    @Test
    public void testDetectWallVertex(){
        // test if the point is a wall vertex
        assertTrue(app.board.detectWallVertex(6,5));
        assertTrue(app.board.detectWallVertex(6,7));
        assertTrue(app.board.detectWallVertex(7,10));
        assertTrue(app.board.detectWallVertex(7,11));

        // text if the point is not a wall vertex
        assertFalse(app.board.detectWallVertex(3,3));
    }

    @Test
    public void testReturnWallByVertex(){
        // test the wall object associated with the given vertex.
        Wall wall = app.board.returnWallByVertex(6,5);
        assertNotNull(wall);
        wall = app.board.returnWallByVertex(6,7);
        assertNotNull(wall);
        wall = app.board.returnWallByVertex(7,10);
        assertNotNull(wall);
        wall = app.board.returnWallByVertex(7,11);
        assertNotNull(wall);
        wall = app.board.returnWallByVertex(3,3);
        assertNull(wall);
    }

    @Test
    public void testDetectWallEdgeCrashAndChange(){
        // test wall crash and no change
        // test right
        Ball ball = new Ball(0, app, 295, 392);
        ball.setxSpeed(10);
        ball.setySpeed(0);
        app.board.detectWallEdgeCrashAndChange(ball, app);
        assertEquals(-10, ball.getxSpeed());

        // test left
        ball.setX(355);
        ball.setY(392);
        ball.setxSpeed(-10);
        ball.setySpeed(0);
        app.board.detectWallEdgeCrashAndChange(ball, app);
        assertEquals(10, ball.getxSpeed());

        //test down
        ball.setX(330);
        ball.setY(355);
        ball.setxSpeed(0);
        ball.setySpeed(10);
        app.board.detectWallEdgeCrashAndChange(ball, app);
        assertEquals(-10, ball.getySpeed());

        //test up
        ball.setX(330);
        ball.setY(418);
        ball.setxSpeed(0);
        ball.setySpeed(-10);
        app.board.detectWallEdgeCrashAndChange(ball, app);
        assertEquals(10, ball.getySpeed());

        // test wall crash and change color
        app.board.bricks[10][10].setColor(1);
        ball = new Ball(0, app, 295, 392);
        ball.setxSpeed(10);
        ball.setySpeed(0);
        app.board.detectWallEdgeCrashAndChange(ball, app);
        assertEquals(-10, ball.getxSpeed());

        // test left
        ball.setX(355);
        ball.setY(392);
        ball.setxSpeed(-10);
        ball.setySpeed(0);
        app.board.detectWallEdgeCrashAndChange(ball, app);
        assertEquals(10, ball.getxSpeed());

        //test down
        ball.setX(330);
        ball.setY(355);
        ball.setxSpeed(0);
        ball.setySpeed(10);
        app.board.detectWallEdgeCrashAndChange(ball, app);
        assertEquals(-10, ball.getySpeed());

        //test up
        ball.setX(330);
        ball.setY(418);
        ball.setxSpeed(0);
        ball.setySpeed(-10);
        app.board.detectWallEdgeCrashAndChange(ball, app);
        assertEquals(10, ball.getySpeed());
    }

    @Test
    public void testDetectLineCrash(){
        // test the ball crash the line
        Line line = new Line();
        line.addPoint(64, 130);
        line.addPoint(65, 130);
        line.addPoint(66, 130);
        app.board.lines.add(line);
        assertTrue(app.board.detectLineCrash(52.5f, 129));
    }

    @Test
    public void testReturnLineVector(){
        //test the normal vectors of the line that the ball has crashed into
        Line line = new Line();
        line.addPoint(64, 130);
        line.addPoint(65, 130);
        line.addPoint(66, 130);
        app.board.lines.add(line);
        Line line1 = new Line();
        line1.addPoint(88, 160);
        line1.addPoint(88, 162);
        app.board.lines.add(line1);
        PVector[] v = app.board.returnLineVector(52.5f, 129);
        assertEquals(v[0].x, 0);
    }

    @Test
    public void testDetectHoleAttracted(){
        // test ball can be attracted by hole
        assertTrue(app.board.detectHoleAttracted(478, 93));
    }

    @Test
    public void testReturnAttractedVector(){
        // test the attraction vector
        PVector v = app.board.returnAttractedVector(478, 93);
        assertNotEquals(0, v.x);
        app.board.returnAttractedVector(0, 0);
    }

    @Test
    public void testBallAttractedChange(){
        // test the ball attracted by the hole
        // test ball not in hole
        int b = app.board.boardBalls;
        Ball ball = new Ball(0, app, 478, 93);
        ball.setxSpeed(1);
        ball.setySpeed(1);
        app.board.ballAttractedChange(ball, app);
        assertEquals(app.board.boardBalls, b);

        // test ball in hole
        ball.setX(499);
        ball.setY(115);
        app.board.ballAttractedChange(ball, app);
        assertNotEquals(app.board.boardBalls, b);

        //test ball in hole when they have same color
        b--;
        ball.setColor(1);
        ball.setX(372);
        ball.setY(276);
        app.board.ballAttractedChange(ball, app);
        assertNotEquals(app.board.boardBalls, b);

        //test ball in hole when they have different color
        b--;
        ball.setX(372);
        ball.setY(372);
        app.board.ballAttractedChange(ball, app);
        assertNotEquals(app.board.boardBalls, b);

        //test all balls in hole
        ball.setX(499);
        ball.setY(115);
        app.board.balls = new ArrayList<>();
        app.board.balls.add(ball);
        app.board.ballAttractedChange(ball, app);
        assertEquals(app.board.balls.size(), 0);

    }

    @Test
    public void draw(){
        // test wall disappeared
        Wall wall = (Wall) app.board.bricks[0][0];
        wall.setCrashTimes(3);
        app.board.draw(app);
        assertTrue(app.board.bricks[0][0] instanceof Tile);

        // test TimedWall
        TimedWall timedWall = (TimedWall) app.board.bricks[3][7];
        timedWall.state = -1;
        app.board.draw(app);
        assertTrue(app.board.bricks[3][7] instanceof Tile);

        // test yellow wall when level over;
        app.board.wall1 = new Wall(4, app, 0, 64);
        app.board.draw(app);
        app.board.wall2 = new Wall(4, app, 2 * 272, 2 * 336 - 64);
        app.board.draw(app);

    }
}
