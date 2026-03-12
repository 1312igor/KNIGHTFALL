package game;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class Wall {
    private Rectangle rect;
    public Wall(double w, double h, double x, double y){
        rect = new Rectangle(w,h);
        rect.setX(x); rect.setY(y);
        rect.setFill(Color.LIGHTBLUE);
    }
    public Rectangle getRect(){ return rect; }
}