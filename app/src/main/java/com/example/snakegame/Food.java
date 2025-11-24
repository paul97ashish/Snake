package com.example.snakegame;

import java.util.Random;

public class Food {
    private int x;
    private int y;
    private final int blockSize;
    private final int numBlocksWide;
    private final int numBlocksHigh;

    public Food(int blockSize, int numBlocksWide, int numBlocksHigh) {
        this.blockSize = blockSize;
        this.numBlocksWide = numBlocksWide;
        this.numBlocksHigh = numBlocksHigh;
        spawn();
    }

    public void spawn() {
        Random random = new Random();
        x = random.nextInt(numBlocksWide);
        y = random.nextInt(numBlocksHigh);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
