package game;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class Bullet {

    private static final double SPEED = 5.0;
    private Rectangle rect;
    private double velocityX, velocityY;

    public Bullet(double x, double y, String direction, Color color, Pane root) {
        rect = new Rectangle(x, y, 8, 5);
        rect.setFill(color);
        if (direction.equals("right")) {
            this.velocityX = SPEED;
        } else {
            this.velocityX = -SPEED;
        }
        this.velocityY = 0;
        root.getChildren().add(rect);
    }

    public Bullet(double x, double y, double vx, double vy, Color color, Pane root) {
        rect = new Rectangle(x, y, 8, 5);
        rect.setFill(color);
        this.velocityX = vx;
        this.velocityY = vy;
        root.getChildren().add(rect);
    }

    public Rectangle getRect() {
        return rect;
    }

    public Color getColor() {
        return (Color) this.rect.getFill();
    }

    public double getVelocityX() {
        return velocityX;
    }

    public double getVelocityY() {
        return velocityY;
    }

    public void update() {
        rect.setX(rect.getX() + velocityX);
        rect.setY(rect.getY() + velocityY);
    }

    public boolean offScreen() {
        return rect.getX() < 0 || rect.getX() > 800 || rect.getY() < 0 || rect.getY() > 450;
    }
}
