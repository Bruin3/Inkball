package inkball;

import processing.core.PVector;

import java.util.ArrayList;

/**
 * The Line class represents a line that can consist of multiple points.
 * It provides functionality to add points, check for collisions with a ball or mouse,
 * and return the normal vector of a line segment. Additionally, it implements
 * the Draw interface to provide a custom drawing behavior for the score.
 */
public class Line extends Coordinate implements Draw{

    /**
     * A list of points (PVector objects).
     * Each PVector contains an x and y coordinate for a point on the line.
     */
    public ArrayList<PVector> points;

    /**
     * Constructs a new Line object with an empty list of points.
     */
    public Line(){
        points = new ArrayList<>();
    }

    /**
     * Adds a point to the line at the specified coordinates.
     *
     * @param x The x-coordinate of the point.
     * @param y The y-coordinate of the point.
     */
    public void addPoint(float x, float y) {
        points.add(new PVector(x, y));
    }

    /**
     * Determines whether a ball at the given coordinates collides with the line.
     *
     * @param x The x-coordinate of the ball.
     * @param y The y-coordinate of the ball.
     * @return true if the ball collides with the line, false otherwise.
     */
    public boolean isBallCrash(float x, float y){
        return isCrash(x, y, 12);
    }

    /**
     * Determines whether the mouse at the given coordinates collides with the line.
     *
     * @param mx The x-coordinate of the mouse.
     * @param my The y-coordinate of the mouse.
     * @return true if the mouse collides with the line, false otherwise.
     */
    public boolean isMouseCrash(float mx, float my) {
        return isCrash(mx, my, 8);
    }

    /**
     * Determines whether a point at (x, y) is within a certain distance of the line.
     *
     * @param x The x-coordinate of the point.
     * @param y The y-coordinate of the point.
     * @param d The distance threshold for a collision.
     * @return true if the point is within distance d from the line, false otherwise.
     */
    public boolean isCrash(float x, float y, float d){
        for (int i = 0; i < points.size() - 1; i++) {
            // p1(x1, y1)
            float x1 = points.get(i).x;
            float y1 = points.get(i).y;
            // p2(x2, y2)
            float x2 = points.get(i + 1).x;
            float y2 = points.get(i + 1).y;
            // Check if the point is close to the line segment
            float dotProduct1 = (x - x1) * (x2 - x1) + (y - y1) * (y2 - y1);
            float dotProduct2 = (x - x2) * (x1 - x2) + (y - y2) * (y1 - y2);
            // If the point is within the distance d of the line
            if (Math.abs((y2 - y1) * x - (x2 - x1) * y + x2 * y1 - y2 * x1) / App.dist(x1, y1, x2, y2) < d){
                if (dotProduct1 > 0 && dotProduct2 > 0){
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Returns the normal vectors of a line segment close to the point (x, y).
     *
     * @param x The x-coordinate of the point.
     * @param y The y-coordinate of the point.
     * @return An array containing two PVector objects representing the normal vectors of the line segment.
     */
    public PVector[] returnLineVector(float x, float y){
        PVector[] v = new PVector[2];
        for (int i = 0; i < points.size() - 1; i++) {
            //p1(x1, y1)
            float x1 = points.get(i).x;
            float y1 = points.get(i).y;
            //p2(x2, y2)
            float x2 = points.get(i + 1).x;
            float y2 = points.get(i + 1).y;
            //The distance between a point and a line
            float dotProduct1 = (x - x1) * (x2 - x1) + (y - y1) * (y2 - y1);
            float dotProduct2 = (x - x2) * (x1 - x2) + (y - y2) * (y1 - y2);
            if (Math.abs((y2 - y1) * x - (x2 - x1) * y + x2 * y1 - y2 * x1) / App.dist(x1, y1, x2, y2) < 12){
                if (dotProduct1 > 0 && dotProduct2 > 0){
                    v[0] = new PVector(y1 - y2, x2 - x1);
                    v[1] = new PVector(y2 - y1, x1 - x2);
                    return v;
                }
            }
        }
        return null;
    }

    /**
     * Draws the line on the application window.
     *
     * @param app The application context used to draw the line.
     */
    public void draw(App app) {
        app.strokeWeight(10);
        for (int i = 0; i < points.size() - 1; i++) {
            PVector p1 = points.get(i);
            PVector p2 = points.get(i + 1);
            app.line(p1.x, p1.y, p2.x, p2.y);
        }
    }
}
