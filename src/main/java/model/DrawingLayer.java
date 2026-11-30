package model;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

public class DrawingLayer {

    private String name;
    private Canvas drawingSurface;
    private boolean visible;
    private DrawingHistory history;



    public DrawingLayer(String name, int width, int height) {
        this.name = name;
        this.drawingSurface = new Canvas(width, height);
        this.visible = true;
        this.history = new DrawingHistory();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Canvas getDrawingSurface() {
        return drawingSurface;
    }

    public GraphicsContext getGraphicsContext() {
        return drawingSurface.getGraphicsContext2D();
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
        drawingSurface.setVisible(visible);
    }

    public DrawingHistory getHistory() {
        return history;
    }

    @Override
    public String toString() {
        if (visible) {
            return name;
        }

        return name + " (Hidden)";
    }
}
