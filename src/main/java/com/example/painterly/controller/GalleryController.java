package com.example.painterly.controller;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.stage.FileChooser;

import javafx.scene.Parent;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.layout.TilePane;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.layout.StackPane;
import java.nio.file.Paths;
import java.util.ArrayList;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
//import com.example.painterly.model.Drawing;
//import com.example.painterly.model.Gallery;
import com.example.painterly.model.Drawing;
import com.example.painterly.model.Gallery;
//import com.example.painterly.com.example.painterly.controller.CanvasController;
import javafx.scene.Scene;
import javafx.stage.Stage;


import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.UUID;
import javafx.geometry.Pos;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class GalleryController {
    @FXML
    private Button optionsButton;
    private ContextMenu optionsMenu;
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> sortComboBox;
    @FXML
    private Button viewMoreButton;
    @FXML
    private TilePane galleryDrawings;
    @FXML
    private Button backButton;
    @FXML


    //Gallery Object manages collection of the drawings
    private Gallery gallery;
    private Drawing selectedDrawing;
    //track the drawings displayed
    private int currentNum = 0;
    //how many appear at a time
    private final int drawingDisplayed = 6;

    private VBox selectedCard;

    @FXML
    public void initialize() {

        gallery = new Gallery();
        //create dropdown menu
        optionsMenu = new ContextMenu();

        MenuItem exportItem = new MenuItem("Export");
        MenuItem importItem = new MenuItem("Import");
        MenuItem deleteItem = new MenuItem("Delete");

        exportItem.setOnAction(event -> handleExport());
        importItem.setOnAction(event -> handleImport());
        deleteItem.setOnAction(event -> handleDelete());

        optionsMenu.getItems().addAll(
                exportItem,
                importItem,
                new SeparatorMenuItem(),
                deleteItem
        );

        exportItem.setDisable(true);
        deleteItem.setDisable(true);
        importItem.setDisable(false);


        optionsMenu.setStyle(
                "-fx-background-color: white;"+"-fx-border-color: #E0D0BD;"+"-fx-border-radius: 5;"+"-fx-background-radius: 5;"
        );

        sortComboBox.getItems().addAll(
                "Search images",
                "Alphabetical [A-Z]",
                "Newest",
                "Oldest"
        );
        sortComboBox.setValue("Newest");
        //create part to for refreshing whenever text of searchbar changes
        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> {
                    currentNum = 0;
                    clearSelection();
                    refreshGallery();
                }
        );
        refreshGallery();
    }

    @FXML
    private void handleOptions() {
       if(optionsMenu.isShowing()){
           optionsMenu.hide();
       } else{
           optionsMenu.show(
                   optionsButton, javafx.geometry.Side.BOTTOM,0,0
           );
       }
    }

    //These next few section are handlers for Import, Export, and Delete, back button and viewmore (Hopefully)
    @FXML
    private void handleImport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Import");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "PNG Images", "*.png")
        );
        File selectedFile = fileChooser.showOpenDialog(galleryDrawings.getScene().getWindow()
        );
        if (selectedFile == null) {
            return;
        }
        try {
            Path drawingFolder = Paths.get(System.getProperty("user.home"), "Painterly", "Drawings");
            Files.createDirectories(drawingFolder);
            String fileName = UUID.randomUUID() + ".png";
            Path savedFile = drawingFolder.resolve(fileName);
            Files.copy(selectedFile.toPath(), savedFile);

            String drawingName = selectedFile.getName().replaceFirst("(?i)\\.png$", "");
            Drawing importedDrawing = new Drawing(drawingName, LocalDate.now(), savedFile.toString()
            );
            gallery.addDrawing(importedDrawing);
            currentNum = 0;
            refreshGallery();
            optionsMenu.hide();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleExport() {
        if (selectedDrawing == null) {
            return;
        }
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                        "PNG Images", "*.png"
                )
        );
        fileChooser.setInitialFileName(selectedDrawing.getName() + ".png"
        );
        File location = fileChooser.showSaveDialog(galleryDrawings.getScene().getWindow());
        if (location == null) {
            return;
        }
        try {
            Files.copy(Paths.get(selectedDrawing.getFilePath()), location.toPath(), StandardCopyOption.REPLACE_EXISTING);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedDrawing == null) {
            return;
        }
        gallery.removeDrawing(selectedDrawing);
        clearSelection();
        refreshGallery();
        optionsMenu.hide();
    }

    //selects drawing when clicked on.
    private void selectDrawing(Drawing drawing, VBox card) {
        if (selectedDrawing != null) {
            selectedCard.setStyle("");
        }
        //tells gallery to remember the selected image(card in this case)
        selectedDrawing = drawing;
        selectedCard = card;
        selectedCard.setStyle(
                "-fx-border-color: #6C63FF;" + "-fx-border-width: 2;" + "-fx-border-radius: 5;" + "-fx-padding: 5;"
        );
        optionsMenu.getItems().get(0).setDisable(false);
        optionsMenu.getItems().get(3).setDisable(false);
    }

    //this section clears the selection from the drawing area
    private void clearSelection() {
        if (selectedCard != null) {
            selectedCard.setStyle("");
        }
        selectedDrawing = null;
        selectedCard = null;

        optionsMenu.getItems().get(0).setDisable(true);
        optionsMenu.getItems().get(3).setDisable(true);
    }

    //this part Handles the sorting changes and such
    @FXML
    private void handleSort() {
        currentNum = 0;
        clearSelection();
        refreshGallery();
    }

    //this part handles the search changes and such
    @FXML
    private void handleSearch() {
        currentNum = 0;
        clearSelection();
        refreshGallery();
    }

    //this section is the refreshgallery method for all the above stuff
    private void refreshGallery() {

        galleryDrawings.getChildren().clear();

        List<Drawing> drawings = new ArrayList<>(
                gallery.sortDrawings(sortComboBox.getValue())
        );

        String search = searchField.getText();

        if (search != null && !search.trim().isEmpty()) {
            drawings.removeIf(drawing ->
                    !drawing.getName().toLowerCase()
                            .contains(search.trim().toLowerCase())
            );
        }

        int endNum = Math.min(
                currentNum + drawingDisplayed, drawings.size()
        );

        for (int i = currentNum; i < endNum; i++) {

            Drawing drawing = drawings.get(i);

            VBox card = new VBox(5);

            // Image Preview
            Image image = new Image(
                    new File(drawing.getFilePath()).toURI().toString()
            );

            ImageView preview = new ImageView(image);

            preview.setFitWidth(150);
            preview.setFitHeight(110);
            preview.setPreserveRatio(true);
            preview.setSmooth(true);

            // Drawing Information
            Label nameLabel = new Label(drawing.getName());
            Label dateLabel = new Label(drawing.getDate().toString());

            card.getChildren().addAll(
                    preview,
                    nameLabel,
                    dateLabel
            );

            card.setPrefWidth(165);
            card.setPrefHeight(160);
            card.setAlignment(Pos.CENTER);

            card.setOnMouseClicked(event -> {

                selectDrawing(drawing, card);

                if (event.getClickCount() == 2) {
                    openDrawing(drawing);
                }
            });

            galleryDrawings.getChildren().add(card);
        }

        viewMoreButton.setDisable(endNum >= drawings.size());
    }

    //this handles the viewMore method
    @FXML
    private void handleViewMore() {
        currentNum += drawingDisplayed;
        refreshGallery();
    }

    //this section handles the back button that takes user back to the welcome screen
    //might need to be looked at to see if works
    @FXML
    private void handleBack() throws IOException {
        Parent root = FXMLLoader.load(
                //check this and make sure it works
                getClass().getResource("/com/example/painterly/welcome-view.fxml")
        );
        backButton.getScene().setRoot(root);
    }

    //this part also needs to be worked out with the CanvasController section
    //NOTE CanvasController needs a section where it can receive drawings from gallery (a loadDrawing) sectib
    //rn it just creates a new canvas everytime, so new method is needed for working with Gallery
    @FXML
    private void openDrawing(Drawing drawing) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/example/painterly/Canvas.fxml"
                    )
            );

            Parent root = loader.load();

            CanvasController controller = loader.getController();

            // Load the selected drawing
            controller.loadDrawing(drawing);

            // Open the canvas window
            Stage stage = (Stage) backButton.getScene().getWindow();

            stage.setScene(new Scene(root, 1100, 700));

            stage.setWidth(1120);
            stage.setHeight(780);

            stage.setMinWidth(1120);
            stage.setMinHeight(780);

            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}






