package inkball;

import processing.core.PVector;
import processing.data.JSONArray;
import processing.data.JSONObject;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import java.util.Set;

/**
 * The Board class represents the game board in the Inkball game.
 * It contains the layout of the game elements, manages balls, walls, holes, and spawners,
 * and handles collision detection and level initialization. Additionally, it implements
 * the Draw interface to provide a custom drawing behavior for the score.
 *
 */
public class Board implements Draw{

    /**
     * 2D array representing the game board with various game elements like walls and tiles.
     */
    public ImgCoordinate[][] bricks;

    /**
     * Records the  wall that turns yellow when the game ends.
     */
    public Wall wall1;

    /**
     * Records the axisymmetric wall that turns yellow when the game ends.
     */
    public Wall wall2;

    /**
     * A HashMap that holds the score increase values when a ball is captured in the correct hole.
     */
    public HashMap<String, Integer> scoreIncreaseFromHoleCapture;

    /**
     * A HashMap that holds the score decrease values when a ball falls into the wrong hole.
     */
    public HashMap<String, Integer> scoreDecreaseFromWrongHole;

    /**
     * The file path of the level layout configuration.
     */
    public String layout;

    /**
     * Handles the spawn interval of the balls.
     */
    public SpawnInterval spawnInterval;

    /**
     * Modifier for score increase from hole capture.
     */
    public double scoreIncreaseFromHoleCaptureModifier;

    /**
     * Modifier for score decrease from wrong hole.
     */
    public double scoreDecreaseFromWrongHoleModifier;

    /**
     * A list of all the balls currently in the game.
     */
    public ArrayList<Ball> balls;

    /**
     * Number of balls currently on the board.
     */
    public int boardBalls;

    /**
     * A list of all the lines drawn by the player.
     */
    public ArrayList<Line> lines;

    /**
     * A list of hole coordinates.
     */
    public ArrayList<PVector> holes;

    /**
     * A list of spawner coordinates.
     */
    public ArrayList<PVector> spawners;

    /**
     * Indicates whether the game should record time when all balls in the right hole.
     */
    public boolean markRecordTime;

    /**
     * Indicates whether the current level has been completed.
     */
    public boolean levelCompleted;

    /**
     * Constructs a Board object and initializes its components like bricks, balls, and spawners.
     *
     * @param app The application context used to manage the game state and resources.
     */
    public Board(App app){
        bricks = new ImgCoordinate[App.BOARD_WIDTH][App.BOARD_WIDTH];
        for (int i = 0; i < App.BOARD_WIDTH; i++) {
            for (int j = 0; j < App.BOARD_HEIGHT; j++) {
                bricks[i][j] = new Tile(app, j * App.CELLSIZE, (i + 2) * App.CELLHEIGHT);
            }
        }
        scoreIncreaseFromHoleCapture = new HashMap<>();
        scoreDecreaseFromWrongHole = new HashMap<>();
        balls = new ArrayList<>();
        boardBalls = 0;
        lines = new ArrayList<>();
        holes = new ArrayList<>();
        spawners = new ArrayList<>();
        spawnInterval = new SpawnInterval();
        markRecordTime = false;
        levelCompleted = false;
        wall1 = null;
        wall2 = null;
    }

    /**
     * Sets the score increase values when a ball is captured in the correct hole.
     *
     * @param json A JSONObject containing the score values for different ball colors.
     */
    public void setScoreIncreaseFromHoleCapture(JSONObject json) {
        Set<String> keys = json.keys();
        for (String color: keys) {
            int mark = json.getInt(color);
            scoreIncreaseFromHoleCapture.put(color, mark);
        }
    }

    /**
     * Sets the score decrease values when a ball falls into the wrong hole.
     *
     * @param json A JSONObject containing the penalty values for different ball colors.
     */
    public void setScoreDecreaseFromWrongHole(JSONObject json) {
        Set<String> keys = json.keys();
        for (String color: keys) {
            int mark = json.getInt(color);
            scoreDecreaseFromWrongHole.put(color, mark);
        }
    }

    /**
     * Initializes the game board layout, spawn intervals, and ball properties for the current level.
     *
     * @param levelInfo A JSONObject containing the level information.
     * @param app The application context used for loading game elements and configurations.
     */
    public void levelInitial(JSONObject levelInfo, App app){
        layout = levelInfo.getString("layout");
        spawnInterval.setSpawnInterval(levelInfo.getInt("spawn_interval"));
        scoreIncreaseFromHoleCaptureModifier = levelInfo.getDouble("score_increase_from_hole_capture_modifier");
        scoreDecreaseFromWrongHoleModifier = levelInfo.getDouble("score_decrease_from_wrong_hole_modifier");
        JSONArray jsonBalls = levelInfo.getJSONArray("balls");
        try (BufferedReader reader = new BufferedReader(new FileReader(layout))) {
            String line;//record line
            int lineNum = 0;//record line number,y
            while ((line = reader.readLine()) != null && lineNum < 18) {
                char[] charLine = line.toCharArray();
                for (int i = 0; i < (Math.min(charLine.length, 18)); i++) {
                    setBricks(lineNum, i, charLine, app);
                    if (charLine[i] == 'B' || charLine[i] == 'H'){
                        i++;
                    }
                }
                lineNum++;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        //read the candidate balls
        for (int i = 0; i < jsonBalls.size(); i++) {
            Ball ball = new Ball(returnNumColor(jsonBalls.getString(i)), app, 17 + i * 30, 20);
            balls.add(ball);
        }
        if (boardBalls == 0){
            app.board.spawnInterval.setFrame(5);
            app.board.spawnInterval.setTime((float) 0);
        }
    }

    /**
     * Returns the corresponding color ID for a given color name.
     *
     * @param color The name of the color.
     * @return The corresponding color ID.
     */
    public int returnNumColor(String color){
        switch (color){
            case "grey":
                return 0;
            case "orange":
                return 1;
            case "blue":
                return 2;
            case "green":
                return 3;
            case "yellow":
                return 4;
        }
        return 0;
    }

    /**
     * Returns the corresponding color name for a given color ID.
     *
     * @param color The ID of the color.
     * @return The corresponding color name.
     */
    public String returnColor(int color){
        switch (color){
            case 0:
                return "grey";
            case 1:
                return "orange";
            case 2:
                return "blue";
            case 3:
                return "green";
            case 4:
                return "yellow";
        }
        return "grey";
    }

    /**
     * Sets up the bricks (e.g., walls, holes, spawners, balls) on the game board based on the input position (j,i).
     *
     * @param i The y-axis position on the board.
     * @param j The x-axis position on the board.
     * @param line The character array in the same line to find the color behind if necessary.
     * @param app The application context used for creating the game elements.
     */
    public void setBricks(int i, int j, char[] line, App app) {
        if (line[j] == 'X' || line[j] == '1' || line[j] == '2' || line[j] == '3' || line[j] == '4'){
            Wall wall = new Wall((line[j] == 'X') ? 0 : (line[j] - '0'), app, j * 32, (i + 2) * 32);
            bricks[i][j] = wall;
        }
        if (line[j] == 'S'){
            Spawner spawner = new Spawner(app, j * 32, (i + 2) * 32);
            spawners.add(new PVector(i, j));
            bricks[i][j] = spawner;
        }
        if (line[j] == 'H'){
            int color = line[j + 1] - '0';
            if (!(color < 0 || color > 4)){
                Hole hole = new Hole(color, app, j * 32, (i + 2) * 32);
                holes.add(new PVector(i ,j));
                bricks[i][j] = hole;
                bricks[i][j + 1] = null;
                bricks[i + 1][j] = null;
                bricks[i + 1][j + 1] = null;
            }
        }
        if (line[j] == 'B'){
            int color = line[j + 1] - '0';
            if (!(color < 0 || color > 4)){
                Ball ball = new Ball(color, app, j * 32 + 4, (i + 2) * 32 + 4);
                ball.setMove(true);//balls in board can move
                boardBalls++;
                balls.add(ball);
            }
        }
        if (line[j] == 'T'){
            TimedWall timedWall = new TimedWall(app, j * 32, (i + 2) * 32);
            bricks[i][j] = timedWall;
        }
    }

    /**
     * Detects if the ball is colliding with a wall's vertex based on the ball's next position,
     * and change wall state and ball color if crashed.
     *
     * @param ball The ball object to check for collision.
     * @param app The application context.
     * @return True if the ball is crashing into a wall's vertex, false otherwise.
     */
    public boolean detectWallVertexCrash(Ball ball, App app){
        float x = ball.getX() + ball.getxSpeed();// ball next position
        float y = ball.getY() + ball.getySpeed();// ball next position
        int a = (int)(x + 24 - (x + 24) % 32);
        int b = (int)(y + 24 - (y + 24) % 32);
        if (a > x){
            if (b > y){
                if ((a - x - 12) * (a - x - 12) + (b - y - 12) * (b - y - 12) < 144){
                    if (detectWallVertex((b - 64) / 32, a / 32)){
                        Wall wall = returnWallByVertex((b - 64) / 32, a / 32);
                        //change wall
                        wall.crashWall(app, ball.getColor());
                        //change ball color
                        if (wall.getColor() != 0){
                            ball.setColor(wall.getColor());
                        }
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Returns the normal vector of the vertex that the ball may be collided with.
     *
     * @param ball The ball object.
     * @return The normal vector of the vertex which may be collided with.
     */
    public PVector returnVertexVector(Ball ball){
        PVector v = new PVector();
        int a = (int)align(ball.getX() + ball.getxSpeed() + 24);
        int b = (int)align(ball.getY() + ball.getySpeed() + 24);
        v.x = (int) (ball.getX() + ball.getxSpeed() + 12 - a);
        v.y = (int) (ball.getY() + ball.getySpeed() + 12 - b);
        return v;
    }

    /**
     * Checks if a point is a vertex of a wall.
     *
     * @param x The x-axis position of the point.
     * @param y The y-axis position of the point.
     * @return True if the point is a wall vertex, false otherwise.
     */
    public boolean detectWallVertex(int x, int y){
        return bricks[x][y] instanceof Wall || bricks[x - 1][y] instanceof Wall || bricks[x][y - 1] instanceof Wall || bricks[x - 1][y - 1] instanceof Wall;
    }

    /**
     * Returns the wall object associated with the given vertex.
     *
     * @param x x-axis position of the vertex.
     * @param y y-axis position of the vertex.
     * @return The wall object at the given vertex.
     */
    public Wall returnWallByVertex(int x, int y){
        if (bricks[x][y] instanceof Wall){
            return (Wall) bricks[x][y];
        }
        if (bricks[x - 1][y] instanceof Wall){
            return (Wall) bricks[x - 1][y];
        }
        if (bricks[x][y - 1] instanceof Wall){
            return (Wall) bricks[x][y - 1];
        }
        if (bricks[x - 1][y - 1] instanceof Wall){
            return (Wall) bricks[x - 1][y - 1];
        }
        return null;
    }

    /**
     * Detects if the ball crashes into a wall's edge and then updates the ball's state as well as wall's color,
     * and play crashed music.
     *
     * @param ball The ball object to check for collision.
     * @param app The application context.
     */
    public void detectWallEdgeCrashAndChange(Ball ball, App app){
        PVector rightWall = new PVector(align(ball.getCenterY()) / 32 - 2, align(ball.getCenterX() + ball.getRadius() + ball.getxSpeed()) / 32);
        PVector leftWall = new PVector(align(ball.getCenterY()) / 32 - 2, align(ball.getX() + ball.getxSpeed()) / 32);
        if (ball.getxSpeed() > 0){
            //right
            if (align(ball.getCenterX() + ball.getRadius()) != align(ball.getCenterX() + ball.getRadius() + ball.getxSpeed()) && bricks[(int) rightWall.x][(int) rightWall.y] instanceof Wall){
                //wall change
                ((Wall) bricks[(int) rightWall.x][(int) rightWall.y]).crashWall(app, ball.getColor());
                //change ball color
                if (bricks[(int) rightWall.x][(int) rightWall.y].getColor() != 0){
                    ball.setColor(bricks[(int) rightWall.x][(int) rightWall.y].getColor(), app);
                }
                //speed change
                ball.setxSpeed(-1 * ball.getxSpeed());
                //play music
                app.musics.get("crashMusic").startMusic();
            }
        } else {
            //left
            if (align(ball.getX() + ball.getxSpeed()) != align(ball.getX()) && bricks[(int) leftWall.x][(int) leftWall.y] instanceof Wall){
                ((Wall) bricks[(int) leftWall.x][(int) leftWall.y]).crashWall(app, ball.getColor());
                if (bricks[(int) leftWall.x][(int) leftWall.y].getColor() != 0){
                    ball.setColor(bricks[(int) leftWall.x][(int) leftWall.y].getColor(), app);
                }
                ball.setxSpeed(-1 * ball.getxSpeed());
                app.musics.get("crashMusic").startMusic();
            }
        }
        PVector downWall = new PVector(align(ball.getCenterY() + ball.getRadius() + ball.getySpeed()) / 32 - 2, align(ball.getCenterX()) / 32);
        PVector upWall =new PVector(align(ball.getY() + ball.getySpeed()) / 32 - 2, align(ball.getCenterX()) / 32);
        if (ball.getySpeed() > 0){
            //down
            if (align(ball.getCenterY() + ball.getRadius()) != align(ball.getCenterY() + ball.getRadius() + ball.getySpeed()) && bricks[(int) (align(ball.getCenterY() + ball.getRadius() + ball.getySpeed()) / 32 - 2)][(int) (align(ball.getCenterX()) / 32)] instanceof Wall) {
                ((Wall) bricks[(int) downWall.x][(int) downWall.y]).crashWall(app, ball.getColor());
                if (bricks[(int) downWall.x][(int) downWall.y].getColor() != 0){
                    ball.setColor(bricks[(int) downWall.x][(int) downWall.y].getColor(), app);
                }
                ball.setySpeed(-1 * ball.getySpeed());
                app.musics.get("crashMusic").startMusic();
            }
        } else {
            //up
            if (align(ball.getY()) != align(ball.getY() + ball.getySpeed()) && bricks[(int) upWall.x][(int) upWall.y] instanceof Wall){
                ((Wall) bricks[(int) upWall.x][(int) upWall.y]).crashWall(app, ball.getColor());
                if (bricks[(int) upWall.x][(int) upWall.y].getColor() != 0){
                    ball.setColor(bricks[(int) upWall.x][(int) upWall.y].getColor(), app);
                }
                ball.setySpeed(-1 * ball.getySpeed());
                app.musics.get("crashMusic").startMusic();
            }
        }
    }

    /**
     * Detects if the ball has crashed into a line.
     *
     * @param x The x-coordinate of the ball's next position.
     * @param y The y-coordinate of the ball's next position.
     * @return True if the ball has crashed into a line, false otherwise.
     */
    public boolean detectLineCrash(float x, float y) {
        for (int i = lines.size() - 1; i >= 0; i--) {
            if (lines.get(i).isBallCrash(x + 12, y + 12)) {
                return lines.get(i).isBallCrash(x + 12, y + 12);
            }
        }
        return false;
    }

    /**
     * Returns the normal vectors of the line that the ball has crashed into.
     *
     * @param x The x-coordinate of the ball's next position.
     * @param y The y-coordinate of the ball's next position.
     * @return The normal vectors of the crashed line.
     */
    public PVector[] returnLineVector(float x, float y) {
        PVector[] v = new PVector[2];
        for (int i = lines.size() - 1; i >= 0; i--) {
            if (lines.get(i).isBallCrash(x + 12, y + 12)) {
                v = lines.get(i).returnLineVector(x + 12, y + 12);
                lines.remove(i);
                break;
            }
        }
        return v;
    }

    /**
     * Aligns the given value to the nearest multiple of 32.
     *
     * @param x The value to be aligned.
     * @return The aligned value.
     */
    public float align(float x){
        return x - x % 32;
    }

    /**
     * Detects if the ball's next position is being attracted by a hole.
     *
     * @param x The x-coordinate of the ball's next position.
     * @param y The y-coordinate of the ball's next position.
     * @return True if the ball is being attracted to a hole, false otherwise.
     */
    public boolean detectHoleAttracted(float x, float y) {
        for(PVector p: holes){
            Hole h = (Hole)bricks[(int) p.x][(int) p.y];
            if (h.isHoleAttracted(x, y)){
                return h.isHoleAttracted(x, y);
            }
        }
        return false;
    }

    /**
     * Returns the attraction vector for the ball when it is near a hole.
     *
     * @param x The x-coordinate of the ball.
     * @param y The y-coordinate of the ball.
     * @return The attraction vector for the ball.
     */
    public PVector returnAttractedVector(float x, float y) {
        PVector f = new PVector();
        for(PVector p: holes){
            Hole h = (Hole)bricks[(int) p.x][(int) p.y];
            if (h.isHoleAttracted(x, y)){
                f = new PVector(h.getX() + 32 - x - 12,h.getY() + 32 - y - 12).normalize().mult((float) (1 / Math.pow(App.dist(h.getX() + 32, h.getY() + 32, x + 12, y + 12), 2) * 20));
                return f;
            }
        }
        return f;
    }


    /**
     * Shrinks the ball when it is being attracted to a hole.
     * Checks if the ball has been successfully captured by the hole and updates the score accordingly and play relevant music.
     *
     * @param ball The ball being attracted by the hole.
     * @param app The application context.
     */
    public void ballAttractedChange(Ball ball, App app) {
        for(PVector p: holes){
            Hole h = (Hole)bricks[(int) p.x][(int) p.y];
            if (h.isHoleAttracted(ball.getX(), ball.getY())){
                float d = App.dist(ball.getX() + 12, ball.getY() + 12, h.getX() + 32, h.getY() + 32);
                ball.setShrink(d / 32);
                if (d < 10){
                    balls.remove(ball);
                    app.board.boardBalls--;
                    if (h.getColor() == 0 || h.getColor() == ball.getColor()) {
                        app.score.setScore((int) (app.score.getScore() + app.board.scoreIncreaseFromHoleCapture.get(returnColor(ball.getColor())) * app.board.scoreIncreaseFromHoleCaptureModifier));
                        app.musics.get("rightHoleMusic").startMusic();
                    }
                    if (h.getColor() != 0 && ball.getColor() != 0 && h.getColor() != ball.getColor()){
                        ball.setShrink(1);
                        app.score.setScore((int) (app.score.getScore() - app.board.scoreDecreaseFromWrongHole.get(returnColor(ball.getColor())) * app.board.scoreDecreaseFromWrongHoleModifier));
                        if (app.board.balls.size() == boardBalls){
                            ball.setX(17);
                        } else {
                            ball.setX(app.board.balls.get(app.board.balls.size() - 1).getX() + 30);
                            ball.frame = app.board.balls.get(app.board.balls.size() - 1).frame;
                        }
                        ball.setY(20);
                        ball.setMove(false);
                        Random random = new Random();
                        ball.setxSpeed(random.nextBoolean() ? 1 : -1);
                        ball.setySpeed(random.nextBoolean() ? 1 : -1);
                        balls.add(ball);
                        app.musics.get("failHoleMusic").startMusic();
                    }
                    if (balls.isEmpty()){
                        markRecordTime = true;
                        app.time.setFrame(0);
                    }
                }
            }
        }

    }

    /**
     * Draws all the game elements on the board, including walls, balls, lines, and spawn intervals.
     * When timedWall's time is up, turn him into tile
     *
     * @param app The application context.
     */
    public void draw(App app) {
        for (int i = 0; i < 18; i++) {
            for (int j = 0; j < 18; j++) {
                if (bricks[i][j] != null){
                    if (bricks[i][j] instanceof Wall){
                        Wall wall = (Wall) bricks[i][j];
                        if (wall.getCrashTimes() == 3){
                            bricks[i][j] = new Tile(app, j * 32, (i + 2) * 32);
                        }
                    }
                    if (bricks[i][j] instanceof TimedWall){
                        TimedWall timedWall = (TimedWall) bricks[i][j];
                        timedWall.tick(app);
                        if (timedWall.state < 0){
                            bricks[i][j] = new Tile(app, j * 32, (i + 2) * 32);
                        }
                    }
                    bricks[i][j].draw(app);
                }
            }
        }

        spawnInterval.draw(app);
        spawnInterval.tick(app);
        app.stroke(0);
        app.rect(14, 14,30 * 5, 36);

        // ball tick
        for (int i = 0; i < balls.size(); i++) {
            balls.get(i).tick(app);
        }
        //ball draw
        for (int i = 0; i < Math.min(balls.size(), 5 + boardBalls); i++) {
            balls.get(i).draw(app);
        }
        //draw lines
        for (int i = 0; i < lines.size(); i++) {
            lines.get(i).draw(app);
        }
        // draw yellow wall
        if (wall1 != null && wall2 != null){
            wall1.draw(app);
            wall2.draw(app);
        }
    }
}
