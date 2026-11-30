package model;

import javafx.scene.image.WritableImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class DrawingHistory {

    private Stack<WritableImage> undoStack;
    private Stack<WritableImage> redoStack;

    private List<String> actions;
    private int currentStep;


    public DrawingHistory() {
        undoStack = new Stack<>();
        redoStack = new Stack<>();

        actions = new ArrayList<>();
        actions.add("Original Canvas");

        currentStep = 0;
    }


    public void saveState(WritableImage image, String action) {

        undoStack.push(image);
        redoStack.clear();


        while (actions.size() > currentStep + 1) {
            actions.remove(actions.size() - 1);
        }

        actions.add(action);
        currentStep++;
    }


    public WritableImage undo(WritableImage currentImage) {

        if (undoStack.isEmpty()) {
            return null;
        }

        redoStack.push(currentImage);
        currentStep--;

        return undoStack.pop();
    }


    public WritableImage redo(WritableImage currentImage) {

        if (redoStack.isEmpty()) {
            return null;
        }

        undoStack.push(currentImage);
        currentStep++;

        return redoStack.pop();
    }


    public List<String> getHistoryList() {

        List<String> historyList = new ArrayList<>();

        for (int i = 0; i < actions.size(); i++) {

            String action = actions.get(i);

            if (i == currentStep) {
                action += " (Current)";
            } else if (i > currentStep) {
                action += " (Undone)";
            }

            historyList.add(action);
        }

        return historyList;
    }
}