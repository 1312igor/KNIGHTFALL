package game;

import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Rectangle;
import javafx.scene.image.Image;

public class Princess {
    private Rectangle rect;
    public Princess(double w, double h, double x, double y, String imagePath){
        rect = new Rectangle(w,h);
        rect.setX(x);
        rect.setY(y);
        // Load image from resources
        Image image = new Image(getClass().getResourceAsStream(imagePath));
        rect.setFill(new ImagePattern(image));
    }
    public Rectangle getRect(){ return rect; }
}