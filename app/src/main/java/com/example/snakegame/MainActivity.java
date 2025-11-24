package com.example.snakegame;

import android.os.Build;
import android.os.Bundle;
import android.view.Display;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements SnakeGameView.GameOverListener {

    private SnakeGameView snakeGameView;
    private Button restartButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Window window = getWindow();
            if (window != null) {
                Display display = getDisplay();
                if (display != null) {
                    Display.Mode[] modes = display.getSupportedModes();
                    float highestRefreshRate = 0;
                    Display.Mode bestMode = null;
                    for (Display.Mode mode : modes) {
                        if (mode.getRefreshRate() > highestRefreshRate) {
                            highestRefreshRate = mode.getRefreshRate();
                            bestMode = mode;
                        }
                    }
                    if (bestMode != null) {
                        WindowManager.LayoutParams params = window.getAttributes();
                        params.preferredDisplayModeId = bestMode.getModeId();
                        window.setAttributes(params);
                    }
                }
            }
        }

        snakeGameView = findViewById(R.id.snakeGameView);
        snakeGameView.setGameOverListener(this);

        restartButton = findViewById(R.id.restartButton);
        restartButton.setOnClickListener(v -> snakeGameView.restart());

        JoystickView joystickView = findViewById(R.id.joystickView);
        joystickView.setOnMoveListener((angle, strength) -> {
            if (strength > 50) { // Only move if joystick is pushed far enough
                if (angle >= 45 && angle < 135) {
                    snakeGameView.setDirection(Snake.UP);
                } else if (angle >= 135 && angle < 225) {
                    snakeGameView.setDirection(Snake.LEFT);
                } else if (angle >= 225 && angle < 315) {
                    snakeGameView.setDirection(Snake.DOWN);
                } else if ((angle >= 315 || angle < 45)) {
                    snakeGameView.setDirection(Snake.RIGHT);
                }
            }
        });
    }

    @Override
    public void onGameOver(boolean isGameOver) {
        runOnUiThread(() -> {
            if (isGameOver) {
                restartButton.setVisibility(View.VISIBLE);
            } else {
                restartButton.setVisibility(View.GONE);
            }
        });
    }
}
