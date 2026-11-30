package com.example.painterly.model;
import java.util.ArrayList;
import java.util.List;
public class Gallery {
    //stores all saved drawings into Gallery
    private List<Drawing> drawings;

    public Gallery() {
        //creates empty collection of drawings
        drawings = new ArrayList<>();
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

    //removes drawing from Gallery Collection
    public void removeDrawing(Drawing drawing) {
        drawings.remove(drawing);
    }

    //Search for drawings in Gallery
    public List<Drawing> searchDrawing(String name) {
        List<Drawing> foundImage = new ArrayList<>();

        if(name == null || name.trim().isEmpty()){
            return loadDrawing();
        }
        for (int i = 0; i < drawings.size(); i++) {
            Drawing drawing = drawings.get(i);
            if (drawing.getName().toLowerCase().contains(name.toLowerCase())) {
                foundImage.add(drawing);
            }
        }
        return foundImage;
    }

    //added sort drawings section to Gallery (seperate dropdown)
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

    //returns a specific group for drawings with startNum being the beggining group and num being the how many retrieved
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
}

