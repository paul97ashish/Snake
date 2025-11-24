package com.example.snakegame;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.util.AttributeSet;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import androidx.core.content.ContextCompat;

public class SnakeGameView extends SurfaceView implements Runnable, SurfaceHolder.Callback {

    private Thread gameThread = null;
    private SurfaceHolder surfaceHolder;
    private volatile boolean playing;
    private Canvas canvas;
    private Paint paint;

    private int screenWidth;
    private int screenHeight;

    private Snake snake;
    private Food food;

    private int blockSize;
    private int numBlocksWide = 40;
    private int numBlocksHigh;

    private int score = 0;
    private int highScore = 0;
    private boolean isGameOver = false;

    private GameOverListener gameOverListener;

    // Game loop variables
    private long lastFrameTime;
    private final long MS_PER_UPDATE = 100; // 10 updates per second
    private long lag = 0;

    private SharedPreferences prefs;


    public interface GameOverListener {
        void onGameOver(boolean isGameOver);
    }

    public SnakeGameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        surfaceHolder = getHolder();
        paint = new Paint();
        surfaceHolder.addCallback(this);
        prefs = context.getSharedPreferences("SnakeGame", Context.MODE_PRIVATE);
        highScore = prefs.getInt("highScore", 0);
    }

    public void setGameOverListener(GameOverListener listener) {
        this.gameOverListener = listener;
    }

    public void restart() {
        if (snake != null) {
            snake.reset();
        }
        if (food != null) {
            food.spawn();
        }
        score = 0;
        isGameOver = false;
        if (gameOverListener != null) {
            gameOverListener.onGameOver(false);
        }
    }

    @Override
    public void run() {
        lastFrameTime = System.currentTimeMillis();
        while (playing) {
            long currentFrameTime = System.currentTimeMillis();
            long elapsed = currentFrameTime - lastFrameTime;
            lastFrameTime = currentFrameTime;
            lag += elapsed;

            while (lag >= MS_PER_UPDATE) {
                if (!isGameOver) {
                    update();
                }
                lag -= MS_PER_UPDATE;
            }

            draw();
        }
    }

    public void update() {
        if (snake != null) {
            snake.move();

            if (snake.checkCollision()) {
                isGameOver = true;
                if (score > highScore) {
                    highScore = score;
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putInt("highScore", highScore);
                    editor.apply();
                }
                if (gameOverListener != null) {
                    gameOverListener.onGameOver(true);
                }
            }

            if (snake.checkFoodCollision(food.getX(), food.getY())) {
                food.spawn();
                score++;
            }
        }
    }

    public void draw() {
        if (surfaceHolder.getSurface().isValid()) {
            canvas = surfaceHolder.lockCanvas();

            canvas.drawColor(ContextCompat.getColor(getContext(), R.color.game_background));

            if (snake != null && food != null) {
                paint.setColor(ContextCompat.getColor(getContext(), R.color.food_color));
                canvas.drawRect(food.getX() * blockSize,
                        food.getY() * blockSize,
                        (food.getX() * blockSize) + blockSize,
                        (food.getY() * blockSize) + blockSize,
                        paint);

                paint.setColor(ContextCompat.getColor(getContext(), R.color.snake_color));
                for (Point p : snake.getBody()) {
                    canvas.drawRect(p.x * blockSize,
                            p.y * blockSize,
                            (p.x * blockSize) + blockSize,
                            (p.y * blockSize) + blockSize,
                            paint);
                }
            }

            paint.setColor(Color.WHITE);
            paint.setTextSize(50);
            canvas.drawText("Score: " + score + "   High Score: " + highScore, 20, 100, paint);

            if (isGameOver) {
                paint.setTextSize(100);
                canvas.drawText("Game Over", screenWidth / 4f, screenHeight / 2f, paint);
            }

            surfaceHolder.unlockCanvasAndPost(canvas);
        }
    }

    public void setDirection(int heading) {
        if (!isGameOver && snake != null) {
            snake.setHeading(heading);
        }
    }

    public void pause() {
        playing = false;
        try {
            if (gameThread != null) {
                gameThread.join();
            }
        } catch (InterruptedException e) {
            // Error
        }
    }

    public void resume() {
        playing = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        screenWidth = width;
        screenHeight = height;
        blockSize = screenWidth / numBlocksWide;
        numBlocksHigh = screenHeight / blockSize;

        snake = new Snake(blockSize, numBlocksWide, numBlocksHigh);
        food = new Food(blockSize, numBlocksWide, numBlocksHigh);

        restart(); // Initial game setup

        if (playing) {
           pause();
        }
        resume();
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        pause();
    }
}
