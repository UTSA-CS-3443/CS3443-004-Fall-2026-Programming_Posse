package com.example.painterly.model;

import java.util.ArrayList;
import java.util.List;
import java.io.File;
import java.time.LocalDate;
import java.time.Instant;
import java.time.ZoneId;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;


public class Gallery {
    private List<Drawing> drawings;

    public Gallery() {
        drawings = new ArrayList<>();
        loadSavedDrawings();
    }

    //returns collection of saved drawing
    //GalleryController uses this to display drawing in Gallery Screen
    public List<Drawing> loadDrawing() {
        return new ArrayList<>(drawings);

    }

    //add drawing to Gallery collection
    //Called when CanvasController saves new Drawing
    public void addDrawing(Drawing drawing) {
        if (drawing != null) {
            drawings.add(drawing);
        }
    }

    public void removeDrawing(Drawing drawing) {

        File file = new File(drawing.getFilePath());

        if (!file.exists() || file.delete()) {
            drawings.remove(drawing);
        }
    }
    public List<Drawing> sortDrawings(String sortType) {
        List<Drawing> sortDrawing = new ArrayList<>(drawings);

        for (int i = 0; i < sortDrawing.size(); i++){
            for(int j = i; j < sortDrawing.size(); j++){
                Drawing first = sortDrawing.get(i);
                Drawing second = sortDrawing.get(j);
                boolean doSwap = false;

                //for (A - Z) swap for sorting option
                if ("Alphabetical [A-Z]".equals(sortType)){
                    if(first.getName().compareToIgnoreCase(
                            second.getName()) > 0){
                        doSwap = true;
                    }
                }
                else if ("Newest".equals(sortType)){
                    if(first.getDate().isBefore(second.getDate())){
                        doSwap = true;
                    }
                }
                else if("Oldest".equals(sortType)){
                    if(first.getDate().isAfter(second.getDate())){
                        doSwap = true;
                    }
                }
                if (doSwap){
                    sortDrawing.set(i, second);
                    sortDrawing.set(j, first);
                }
            }
        }
        return sortDrawing;

    }
    public List<Drawing> viewMore(int startNum, int num) {
        ArrayList<Drawing> foundImage = new ArrayList<>();
        if (startNum < 0 || num <= 0 || startNum >= drawings.size()) {
            return foundImage;
        }
        for (int i = 0; i < num && startNum + i < drawings.size(); i++) {
            foundImage.add(drawings.get(startNum + i));
        }
        return foundImage;
    }

    private void loadSavedDrawings() {

        File folder = new File(
                System.getProperty("user.home"),
                "Painterly/Drawings"
        );

        folder.mkdirs();

        File[] files = folder.listFiles();

        if (files != null) {

            for (File file : files) {

                if (file.isFile() &&
                        file.getName().toLowerCase().endsWith(".png")) {

                    String fileName = file.getName().replaceFirst(
                            "(?i)\\.png$", ""
                    );
                    //This finds the matching txt
                    File nameFile = new File(folder, fileName + ".txt");
                            String name;
                    if(nameFile.exists()){
                        try{
                            name = Files.readString(nameFile.toPath());
                        } catch (IOException e){
                            e.printStackTrace();
                            name = fileName;
                        }
                    } else {
                        name = fileName;
                    }

                    LocalDate date = Instant.ofEpochMilli(file.lastModified())
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate();

                    Drawing drawing = new Drawing(
                            name,
                            date,
                            file.getAbsolutePath()
                    );

                    drawings.add(drawing);
                }
            }
        }
    }
}

