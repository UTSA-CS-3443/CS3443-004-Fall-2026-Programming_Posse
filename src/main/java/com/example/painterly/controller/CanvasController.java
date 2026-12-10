package com.example.painterly.controller; //push

import javafx.fxml.FXML;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ListView;
import javafx.scene.control.Slider;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import java.io.IOException;
import javafx.scene.SnapshotParameters;

import com.example.painterly.model.DrawingLayer;
import javafx.scene.Scene;

import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import com.example.painterly.model.Canvas;

import com.example.painterly.model.LayerManager;
import com.example.painterly.model.Tool;

import javafx.scene.control.ComboBox;
import com.example.painterly.model.BrushType;
import java.util.Random;

import javafx.embed.swing.SwingFXUtils;
import javafx.stage.FileChooser;
import javax.imageio.ImageIO;
import java.io.File;

import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.transform.Scale;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import javafx.scene.image.Image;
import com.example.painterly.model.Drawing;

public class CanvasController {

    @FXML
    private StackPane canvasContainer;

    @FXML
    private Label canvasNameLabel;

    @FXML
    private StackPane canvasContent;

    @FXML
    private ListView<DrawingLayer> layerList;

    @FXML
    private Slider brushSizeSlider;

    @FXML
    private ColorPicker brushColorPicker;

    private Canvas canvas;
    private LayerManager layerManager;
    private Tool selectedTool = Tool.PENCIL;
    private Stage historyStage;
    private ListView<String> historyListView;
    private double startX;
    private double startY;
    private File currentFile = null;

    public Canvas getCanvas(){
        return canvas;
    }

    public CanvasController() {
    }

    @FXML
    public void initialize() {

        int width = (int) canvasContainer.getPrefWidth();
        int height = (int) canvasContainer.getPrefHeight();

        canvas = new Canvas(
                "Untitled",
                width,
                height,
                Color.WHITE
        );

        layerManager = new LayerManager(width, height);

        canvasContainer.setMinSize(width, height);
        canvasContainer.setMaxSize(width, height);

        refreshLayers();

        brushColorPicker.setValue(Color.BLACK);
        brushSizeSlider.setValue(5);

        brushTypeSelector.getItems().addAll(BrushType.values());
        brushTypeSelector.setValue(BrushType.ROUND);

        brushTypeSelector.setOnAction(event -> {
            selectedBrush = brushTypeSelector.getValue();
        });

        brushSizeSlider.valueProperty().addListener(
                (observable, oldValue, newValue) -> {
                    canvas.setBrushSize(newValue.intValue());
                }
        );

        brushColorPicker.setOnAction(event -> {
            canvas.setBrushColor(brushColorPicker.getValue());
        });

        layerList.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldLayer, newLayer) -> {

                    if (newLayer != null) {
                        layerManager.selectLayer(newLayer);
                        refreshHistory();
                    }
                });

        canvasContainer.setOnMousePressed(this::mousePressed);
        canvasContainer.setOnMouseDragged(this::mouseDragged);
        canvasContainer.setOnMouseReleased(this::mouseReleased);



        canvasContainer.getTransforms().add(zoomTransform);

        zoomSlider.valueProperty().addListener(
                (observable, oldValue, newValue) -> {
                    updateZoom(newValue.doubleValue());
                }
        );

        updateZoom(100);

        // this watches for size changes
        canvasScrollPane.viewportBoundsProperty().addListener(
                (observable, oldBounds, newBounds) -> updateCanvasContentSize()
        );

        canvasContainer.boundsInParentProperty().addListener(
                (observable, oldBounds, newBounds) -> updateCanvasContentSize()
        );

        updateCanvasContentSize();
    }
        // calculates how large the wrapper needs to be
    private void updateCanvasContentSize() {

        double viewportWidth = canvasScrollPane.getViewportBounds().getWidth();
        double viewportHeight = canvasScrollPane.getViewportBounds().getHeight();

        double canvasWidth = canvasContainer.getBoundsInParent().getWidth();
        double canvasHeight = canvasContainer.getBoundsInParent().getHeight();

        canvasContent.setMinSize(
                Math.max(viewportWidth, canvasWidth),
                Math.max(viewportHeight, canvasHeight)
        );
    }

    private void updateZoom(double percentage) {

        double scale = percentage / 100.0;

        zoomTransform.setX(scale);
        zoomTransform.setY(scale);

        zoomLabel.setText((int) percentage + "%");

        canvasScrollPane.requestLayout();
    }


    @FXML
    private void zoomIn() {

        zoomSlider.setValue(zoomSlider.getValue() + 25);
    }


    @FXML
    private void zoomOut() {

        zoomSlider.setValue(zoomSlider.getValue() - 25);
    }


    @FXML
    private void fitCanvas() {

        double availableWidth =
                canvasScrollPane.getViewportBounds().getWidth();

        double availableHeight =
                canvasScrollPane.getViewportBounds().getHeight();

        double scaleX = availableWidth / canvas.getWidth();
        double scaleY = availableHeight / canvas.getHeight();

        double scale = Math.min(scaleX, scaleY);

        zoomSlider.setValue(scale * 100);
    }


    private void refreshLayers() {

        canvasContainer.getChildren().clear();

        for (DrawingLayer layer : layerManager.getLayers()) {

            layer.getDrawingSurface().setMouseTransparent(true);

            canvasContainer.getChildren().add(
                    layer.getDrawingSurface()
            );
        }

        layerList.getItems().clear();


        for (int i = layerManager.getLayers().size() - 1;
             i >= 0; i--) {

            layerList.getItems().add(
                    layerManager.getLayers().get(i)
            );
        }

        layerList.getSelectionModel().select(
                layerManager.getActiveLayer()
        );
    }


    @FXML
    public void addLayer() {

        layerManager.addLayer();
        refreshLayers();
    }


    @FXML
    public void deleteLayer() {

        layerManager.deleteLayer();
        refreshLayers();
    }


    @FXML
    public void moveLayerUp() {

        layerManager.moveLayerUp();
        refreshLayers();
    }


    @FXML
    public void moveLayerDown() {

        layerManager.moveLayerDown();
        refreshLayers();
    }


    @FXML
    public void toggleLayerVisibility() {

        layerManager.toggleVisibility();
        refreshLayers();
    }


    @FXML
    public void selectPencil() {
        selectedTool = Tool.PENCIL;
    }

    @FXML
    public void selectEraser() {
        selectedTool = Tool.ERASER;
    }

    @FXML
    public void selectCircle() {
        selectedTool = Tool.CIRCLE;
    }

    @FXML
    public void selectRectangle() {
        selectedTool = Tool.RECTANGLE;
    }

    @FXML
    public void selectEyedropper() {
        selectedTool = Tool.EYEDROPPER;
    }


    private void mousePressed(MouseEvent event) {

        DrawingLayer layer = layerManager.getActiveLayer();

        if (layer == null || !layer.isVisible()) {
            return;
        }

        startX = event.getX();
        startY = event.getY();


        if (selectedTool == Tool.PENCIL
                || selectedTool == Tool.ERASER
                || selectedTool == Tool.RECTANGLE
                || selectedTool == Tool.CIRCLE) {

            saveHistory();
        }


        if (selectedTool == Tool.EYEDROPPER) {

            int x = (int) startX;
            int y = (int) startY;

            if (x >= 0 && x < canvas.getWidth()
                    && y >= 0 && y < canvas.getHeight()) {

                WritableImage image =
                        canvasContainer.snapshot(null, null);

                Color color = image.getPixelReader().getColor(x, y);

                canvas.setBrushColor(color);
                brushColorPicker.setValue(color);
            }
        } else if (selectedTool == Tool.PENCIL) {

            drawBrush(startX, startY);
        } else if (selectedTool == Tool.ERASER) {

            eraseAt(startX, startY);
        }
    }


    private void mouseDragged(MouseEvent event) {

        DrawingLayer layer = layerManager.getActiveLayer();

        if (layer == null || !layer.isVisible()) {
            return;
        }

        double x = event.getX();
        double y = event.getY();


        if (selectedTool == Tool.PENCIL) {

            drawBrushLine(
                    startX,
                    startY,
                    x,
                    y
            );

            startX = x;
            startY = y;
        } else if (selectedTool == Tool.ERASER) {

            double distance = Math.hypot(
                    x - startX,
                    y - startY
            );

            int steps = Math.max(
                    1,
                    (int) Math.ceil(distance)
            );

            for (int i = 0; i <= steps; i++) {

                double px = startX + (x - startX) * i / steps;
                double py = startY + (y - startY) * i / steps;

                eraseAt(px, py);
            }

            startX = x;
            startY = y;
        }
    }


    private void eraseAt(double x, double y) {

        DrawingLayer layer = layerManager.getActiveLayer();

        GraphicsContext gc = layer.getGraphicsContext();

        double size = canvas.getBrushSize();

        gc.clearRect(
                x - size / 2,
                y - size / 2,
                size,
                size
        );
    }


    private void mouseReleased(MouseEvent event) {

        DrawingLayer layer = layerManager.getActiveLayer();

        if (layer == null || !layer.isVisible()) {
            return;
        }

        double x = event.getX();
        double y = event.getY();

        double left = Math.min(startX, x);
        double top = Math.min(startY, y);

        double width = Math.abs(x - startX);
        double height = Math.abs(y - startY);

        GraphicsContext gc = layer.getGraphicsContext();

        gc.setStroke(canvas.getBrushColor());
        gc.setLineWidth(canvas.getBrushSize());

        if (selectedTool == Tool.RECTANGLE) {

            gc.strokeRect(left, top, width, height);

        } else if (selectedTool == Tool.CIRCLE) {

            double size = Math.min(width, height);

            gc.strokeOval(left, top, size, size);
        }

        refreshHistory();
    }

    @FXML
    public void clearCanvas() {

        DrawingLayer layer = layerManager.getActiveLayer();

        if (layer == null || !layer.isVisible()) {
            return;
        }


        saveHistory("Clear Canvas");

        GraphicsContext gc = layer.getGraphicsContext();

        gc.clearRect(
                0,
                0,
                layer.getDrawingSurface().getWidth(),
                layer.getDrawingSurface().getHeight()
        );

        refreshHistory();
    }


    @FXML
    public void undo() {

        DrawingLayer layer = layerManager.getActiveLayer();

        if (layer == null) {
            return;
        }

        WritableImage currentImage = captureLayer(layer);

        WritableImage previousImage =
                layer.getHistory().undo(currentImage);

        restoreImage(previousImage);

        refreshHistory();
    }

    @FXML
    public void redo() {

        DrawingLayer layer = layerManager.getActiveLayer();

        if (layer == null) {
            return;
        }

        WritableImage currentImage = captureLayer(layer);

        WritableImage nextImage =
                layer.getHistory().redo(currentImage);

        restoreImage(nextImage);

        refreshHistory();
    }

    @FXML
    public void openHistory() {


        if (historyStage != null) {
            historyStage.toFront();
            return;
        }

        historyStage = new Stage();
        historyStage.setTitle("Drawing History");

        historyListView = new ListView<>();

        VBox layout = new VBox(10);
        layout.setStyle("-fx-padding: 10;");

        layout.getChildren().add(historyListView);

        Scene scene = new Scene(layout, 300, 400);

        historyStage.setScene(scene);

        historyStage.setOnHidden(event -> {
            historyStage = null;
            historyListView = null;
        });

        refreshHistory();

        historyStage.show();
    }

    @FXML
    private ComboBox<BrushType> brushTypeSelector;

    private BrushType selectedBrush = BrushType.ROUND;
    private Random random = new Random();


    private void refreshHistory() {

        if (historyListView == null) {
            return;
        }

        DrawingLayer layer = layerManager.getActiveLayer();

        if (layer == null) {
            historyListView.getItems().clear();
            return;
        }

        historyListView.getItems().setAll(
                layer.getHistory().getHistoryList()
        );


        for (int i = 0; i < historyListView.getItems().size(); i++) {

            String item = historyListView.getItems().get(i);

            if (item.endsWith("(Current)")) {
                historyListView.getSelectionModel().select(i);
                historyListView.scrollTo(i);
                break;
            }
        }
    }

    private void saveHistory() {

        if (selectedTool == Tool.PENCIL) {

            saveHistory(selectedBrush.toString() + " Brush");

        } else {

            saveHistory(selectedTool.toString());
        }
    }

    private void saveHistory(String action) {

        DrawingLayer layer = layerManager.getActiveLayer();

        if (layer == null) {
            return;
        }

        WritableImage image = captureLayer(layer);

        layer.getHistory().saveState(image, action);
    }


    private void restoreImage(WritableImage image) {

        DrawingLayer layer = layerManager.getActiveLayer();

        if (layer == null || image == null) {
            return;
        }

        GraphicsContext gc = layer.getGraphicsContext();

        gc.clearRect(
                0,
                0,
                layer.getDrawingSurface().getWidth(),
                layer.getDrawingSurface().getHeight()
        );

        gc.drawImage(image, 0, 0);
    }

    private void drawBrush(double x, double y) {

        DrawingLayer layer = layerManager.getActiveLayer();

        if (layer == null || !layer.isVisible()) {
            return;
        }

        GraphicsContext gc = layer.getGraphicsContext();

        double size = canvas.getBrushSize();
        Color color = canvas.getBrushColor();

        switch (selectedBrush) {

            case ROUND:

                gc.setFill(color);

                gc.fillOval(
                        x - size / 2,
                        y - size / 2,
                        size,
                        size
                );
                break;

            case SQUARE:

                gc.setFill(color);

                gc.fillRect(
                        x - size / 2,
                        y - size / 2,
                        size,
                        size
                );
                break;

            case MARKER:

                gc.setFill(new Color(
                        color.getRed(),
                        color.getGreen(),
                        color.getBlue(),
                        0.3
                ));

                gc.fillOval(
                        x - size / 2,
                        y - size / 2,
                        size,
                        size
                );
                break;

            case SPRAY:

                gc.setFill(color);

                for (int i = 0; i < size * 2; i++) {

                    double offsetX =
                            (random.nextDouble() - 0.5) * size;

                    double offsetY =
                            (random.nextDouble() - 0.5) * size;

                    if (offsetX * offsetX + offsetY * offsetY
                            <= (size / 2) * (size / 2)) {

                        gc.fillOval(
                                x + offsetX,
                                y + offsetY,
                                1.5,
                                1.5
                        );
                    }
                }
                break;
        }
    }

    private void drawBrushLine(double x1, double y1,
                               double x2, double y2) {

        double distance = Math.hypot(
                x2 - x1,
                y2 - y1
        );

        int steps = Math.max(
                1,
                (int) Math.ceil(distance)
        );

        for (int i = 0; i <= steps; i++) {

            double x = x1 + (x2 - x1) * i / steps;
            double y = y1 + (y2 - y1) * i / steps;

            drawBrush(x, y);
        }
    }

    public void applyCanvasSettings(String name, int width, int height, Color background) { //

        // Update canvas model
        canvas.setName(name);
        canvas.setWidth(width);
        canvas.setHeight(height);
        canvas.setBackgroundColor(background);

        // Resize canvas container
        canvasContainer.setPrefSize(width, height);
        canvasContainer.setMinSize(width, height);
        canvasContainer.setMaxSize(width, height);

        // Resize drawing layers
        layerManager.resizeLayers(width, height);

        canvasNameLabel.setText(name);

        // Apply background color
        canvasContainer.setStyle(
                "-fx-background-color: " +
                        String.format("#%02X%02X%02X",
                                (int)(background.getRed() * 255),
                                (int)(background.getGreen() * 255),
                                (int)(background.getBlue() * 255))
        );

        refreshLayers();
        canvasContainer.requestLayout();
    }

    private WritableImage captureLayer(DrawingLayer layer) {

        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);

        return layer.getDrawingSurface().snapshot(parameters, null);
    }

    @FXML
    private void openCanvasSettings() throws IOException {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/example/painterly/CanvasSettings.fxml")
        );

        Parent root = loader.load();

        CanvasSettingsController settingsController =
                loader.getController();

        settingsController.setCurrentSettings(
                canvas.getName(),
                canvas.getWidth(),
                canvas.getHeight(),
                canvas.getBackgroundColor()
        );

        settingsController.setCallback((name, width, height, background) -> {

            canvas.setName(name);
            canvasNameLabel.setText(name);
            canvas.setWidth(width);
            canvas.setHeight(height);
            canvas.setBackgroundColor(background);

            canvasContainer.setPrefSize(width, height);
            canvasContainer.setMinSize(width, height);
            canvasContainer.setMaxSize(width, height);

            layerManager.resizeLayers(width, height);

            canvasContainer.setStyle(
                    "-fx-background-color: " +
                            String.format("#%02X%02X%02X",
                                    (int)(background.getRed() * 255),
                                    (int)(background.getGreen() * 255),
                                    (int)(background.getBlue() * 255))
            );

            canvasContainer.requestLayout();
        });

        Stage stage = new Stage();
        stage.setTitle("Canvas Settings");
        stage.setScene(new Scene(root));
        stage.show();
    }

    @FXML
    private void handleBack() throws IOException {

        Parent root = FXMLLoader.load(
                getClass().getResource("/com/example/painterly/welcome-view.fxml")
        );

        Stage stage = (Stage) canvasContainer.getScene().getWindow();

        stage.setMinWidth(0);
        stage.setMinHeight(0);

        stage.setScene(new Scene(root, 600, 500));

        stage.sizeToScene();
        stage.centerOnScreen();
    }

    /**
     * Saves the drawing as a flattened PNG.
     * @throws IOException
     */
    @FXML
    private void handleSave() throws IOException {

        Path drawingFolder = Paths.get(
                System.getProperty("user.home"),
                "Painterly",
                "Drawings"
        );

        Files.createDirectories(drawingFolder);

        String fileName = canvas.getName()
                .replaceAll("[\\\\/:*?\"<>|]", "_");

        if (fileName.isBlank()) {
            fileName = "Untitled";
        }

        File file = drawingFolder.resolve(fileName + ".png").toFile();

        saveDrawingToFile(file);

        currentFile = file;    }

    @FXML
    private void handleQuickSave() throws IOException {

        if (currentFile == null) {

            handleSave();

        } else {

            saveDrawingToFile(currentFile);
        }
    }

    private void saveDrawingToFile(File file) throws IOException {

        // Save without applying the current zoom level
        javafx.scene.SnapshotParameters parameters =
                new javafx.scene.SnapshotParameters();

        parameters.setTransform(new Scale(
                1.0 / zoomTransform.getX(),
                1.0 / zoomTransform.getY()
        ));

        WritableImage image = canvasContainer.snapshot(parameters, null);

        ImageIO.write(
                SwingFXUtils.fromFXImage(image, null),
                "png",
                file
        );

        // Save a copy to the gallery
        Path drawingFolder = Paths.get(
                System.getProperty("user.home"),
                "Painterly",
                "Drawings"
        );

        Files.createDirectories(drawingFolder); //

        Path savedFile = drawingFolder.resolve(
            file.getName());

        if (!file.toPath().toAbsolutePath().normalize()
                .equals(savedFile.toAbsolutePath().normalize())) {

            Files.copy(
                    file.toPath(),
                    savedFile,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }
        // Save the canvas name for the Gallery //
        String fileName = savedFile.getFileName().toString()
                .replaceFirst("(?i)\\.png$", "");

        Path nameFile = drawingFolder.resolve(fileName + ".txt");

        Files.writeString(nameFile, canvas.getName());
    }
    
    public void loadDrawing(Drawing drawing) throws IOException {

        // Load the saved image
        File file = new File(drawing.getFilePath());

        Image image = new Image(file.toURI().toString());

        if (image.isError()) {
            throw new IOException("Unable to load drawing.");
        }

        int width = (int) image.getWidth();
        int height = (int) image.getHeight();

        // Update canvas information
        canvas.setName(drawing.getName());
        canvas.setWidth(width);
        canvas.setHeight(height);

        canvasNameLabel.setText(drawing.getName());
        // Resize the canvas container
        canvasContainer.setPrefSize(width, height);
        canvasContainer.setMinSize(width, height);
        canvasContainer.setMaxSize(width, height);

        // Create a layer for the saved drawing
        layerManager = new LayerManager(width, height);

        refreshLayers();

        // Draw the saved image onto the active layer
        DrawingLayer layer = layerManager.getActiveLayer();

        GraphicsContext gc = layer.getGraphicsContext();

        gc.drawImage(image, 0, 0);

        currentFile = file;
    }

    @FXML
    private ScrollPane canvasScrollPane;

    @FXML
    private Slider zoomSlider;

    @FXML
    private Label zoomLabel;

    private final Scale zoomTransform = new Scale(1, 1, 0, 0);


}


