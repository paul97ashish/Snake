package com.example.snakegame;

import android.graphics.Point;
import java.util.ArrayList;
import java.util.List;

public class Snake {
    private final List<Point> body;
    private int heading; // 0=UP, 1=RIGHT, 2=DOWN, 3=LEFT
    private final int blockSize;
    private final int numBlocksWide;
    private final int numBlocksHigh;

    public static final int UP = 0;
    public static final int RIGHT = 1;
    public static final int DOWN = 2;
    public static final int LEFT = 3;

    public Snake(int blockSize, int numBlocksWide, int numBlocksHigh) {
        this.blockSize = blockSize;
        this.numBlocksWide = numBlocksWide;
        this.numBlocksHigh = numBlocksHigh;
        this.body = new ArrayList<>();
        reset();
    }

    public void reset() {
        body.clear();
        // Start in the middle
        body.add(new Point(numBlocksWide / 2, numBlocksHigh / 2));
        heading = RIGHT;
    }

    public void move() {
        // Move the body
        for (int i = body.size() - 1; i > 0; i--) {
            body.get(i).x = body.get(i - 1).x;
            body.get(i).y = body.get(i - 1).y;
        }

        // Move the head
        Point head = body.get(0);
        switch (heading) {
            case UP:
                head.y--;
                break;
            case RIGHT:
                head.x++;
                break;
            case DOWN:
                head.y++;
                break;
            case LEFT:
                head.x--;
                break;
        }

        // Wrap around
        if (head.x < 0) {
            head.x = numBlocksWide - 1;
        } else if (head.x >= numBlocksWide) {
            head.x = 0;
        }
        if (head.y < 0) {
            head.y = numBlocksHigh - 1;
        } else if (head.y >= numBlocksHigh) {
            head.y = 0;
        }
    }

    public boolean checkCollision() {
        Point head = body.get(0);

        // Check self collision
        for (int i = 1; i < body.size(); i++) {
            if (head.x == body.get(i).x && head.y == body.get(i).y) {
                return true;
            }
        }

        return false;
    }

    public boolean checkFoodCollision(int foodX, int foodY) {
        Point head = body.get(0);
        if (head.x == foodX && head.y == foodY) {
            // Add a new segment at the end
            body.add(new Point(body.get(body.size() - 1)));
            return true;
        }
        return false;
    }

    public void setHeading(int heading) {
        // Prevent 180 degree turns
        if ((this.heading == UP && heading == DOWN) ||
                (this.heading == DOWN && heading == UP) ||
                (this.heading == LEFT && heading == RIGHT) ||
                (this.heading == RIGHT && heading == LEFT)) {
            return;
        }
        this.heading = heading;
    }

    public List<Point> getBody() {
        return body;
    }
}
