package com.example.painterly.model;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.image.WritableImage;
import javafx.scene.SnapshotParameters;
import javafx.scene.paint.Color;

public class LayerManager {

    private List<DrawingLayer> layers;
    private DrawingLayer activeLayer;

    private int width;
    private int height;
    private int layerCount;


    public LayerManager(int width, int height) {
        layers = new ArrayList<>();

        this.width = width;
        this.height = height;

        layerCount = 0;

        addLayer();
    }

    public void addLayer() {

        layerCount++;

        DrawingLayer layer = new DrawingLayer(
                "Layer " + layerCount,
                width,
                height
        );

        layers.add(layer);
        activeLayer = layer;
    }

    public void deleteLayer() {

        if (layers.size() <= 1) {
            return;
        }

        layers.remove(activeLayer);
        activeLayer = layers.get(layers.size() - 1);
    }

    public void selectLayer(DrawingLayer layer) {

        if (layers.contains(layer)) {
            activeLayer = layer;
        }
    }

    public void moveLayerUp() {

        int index = layers.indexOf(activeLayer);

        if (index >= 0 && index < layers.size() - 1) {
            layers.remove(index);
            layers.add(index + 1, activeLayer);
        }
    }

    public void moveLayerDown() {

        int index = layers.indexOf(activeLayer);

        if (index > 0) {
            layers.remove(index);
            layers.add(index - 1, activeLayer);
        }
    }

    public void toggleVisibility() {

        if (activeLayer != null) {
            activeLayer.setVisible(!activeLayer.isVisible());
        }
    }

    public DrawingLayer getActiveLayer() {
        return activeLayer;
    }

    public List<DrawingLayer> getLayers() {
        return layers;
    }


    public void resizeLayers(int width, int height) {

        this.width = width;
        this.height = height;

        for (DrawingLayer layer : layers) {

            SnapshotParameters parameters = new SnapshotParameters();
            parameters.setFill(Color.TRANSPARENT);

            WritableImage image =
                    layer.getDrawingSurface().snapshot(parameters, null);

            layer.getDrawingSurface().setWidth(width);
            layer.getDrawingSurface().setHeight(height);

            layer.getGraphicsContext().clearRect(0, 0, width, height);
            layer.getGraphicsContext().drawImage(image, 0, 0);
        }
    }
}