package model;

import javafx.scene.painterly.Color;

public class Canvas {

    private String name;
    private int width;
    private int height;
    private Color backgroundColor;
    private int brushSize;
    private Color brushColor;

    public Canvas(String name, int width, int height,
                  Color backgroundColor) {

        this.name = name;
        this.width = width;
        this.height = height;
        this.backgroundColor = backgroundColor;
        this.brushSize = 5;
        this.brushColor = Color.BLACK;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public Color getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(Color color) {
        this.backgroundColor = color;
    }

    public int getBrushSize() {
        return brushSize;
    }

    public void setBrushSize(int size) {
        this.brushSize = size;
    }

    public Color getBrushColor() {
        return brushColor;
    }

    public void setBrushColor(Color color) {
        this.brushColor = color;
    }
}
