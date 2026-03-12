package game;

import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Rectangle;
import javafx.scene.image.Image;

public class Player {

    private static final double SPEED = 2.5;
    private Rectangle rect;
    private boolean goUp, goDown, goLeft, goRight;
    private String facing = "right";
    private Color bulletColor;
    private String controlType;
    private int lives = 3;

    public Player(double w, double h, double x, double y, String imagePath, Color bulletColor, String controlType) {
        rect = new Rectangle(w, h);
        rect.setX(x);
        rect.setY(y);
        Image image = new Image(getClass().getResourceAsStream(imagePath));
        rect.setFill(new ImagePattern(image));
        this.bulletColor = bulletColor;
        this.controlType = controlType;
    }

    public Rectangle getRect() {
        return rect;
    }

    public void keyPressed(KeyCode code) {
        if ("WASD".equals(controlType)) {
            switch (code) {
                case W: goUp = true; break;
                case S: goDown = true; break;
                case A: goLeft = true; facing = "left"; break;
                case D: goRight = true; facing = "right"; break;
            }
        } else if ("ARROWS".equals(controlType)) {
            switch (code) {
                case UP: goUp = true; break;
                case DOWN: goDown = true; break;
                case LEFT: goLeft = true; facing = "left"; break;
                case RIGHT: goRight = true; facing = "right"; break;
            }
        }
    }

    public void keyReleased(KeyCode code) {
        if ("WASD".equals(controlType)) {
            switch (code) {
                case W: goUp = false; break;
                case S: goDown = false; break;
                case A: goLeft = false; break;
                case D: goRight = false; break;
            }
        } else if ("ARROWS".equals(controlType)) {
            switch (code) {
                case UP: goUp = false; break;
                case DOWN: goDown = false; break;
                case LEFT: goLeft = false; break;
                case RIGHT: goRight = false; break;
            }
        }
    }

    public void update() {
        if (goUp) rect.setY(rect.getY() - SPEED);
        if (goDown) rect.setY(rect.getY() + SPEED);
        if (goLeft) rect.setX(rect.getX() - SPEED);
        if (goRight) rect.setX(rect.getX() + SPEED);
    }

    public Bullet createBullet(Pane root) {
        return new Bullet(rect.getX() + rect.getWidth() / 2, rect.getY() + rect.getHeight() / 2, facing, this.bulletColor, root);
    }

    public void collideWith(Wall wall) {
        if (rect.getBoundsInParent().intersects(wall.getRect().getBoundsInParent())) {
            if (goUp) rect.setY(rect.getY() + SPEED);
            if (goDown) rect.setY(rect.getY() - SPEED);
            if (goLeft) rect.setX(rect.getX() + SPEED);
            if (goRight) rect.setX(rect.getX() - SPEED);
        }
    }

    public void loseLife() {
        lives--;
    }

    public boolean isAlive() {
        return lives > 0;
    }

    public int getLives() {
        return lives;
    }
}
