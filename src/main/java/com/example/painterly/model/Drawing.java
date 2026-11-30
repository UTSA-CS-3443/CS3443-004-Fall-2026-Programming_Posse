package com.example.painterly.model;
import java.time.LocalDate;
//Attributes
public class Drawing {
    private String name;
    //changed date to LocalDate so easier with sort
    private LocalDate date;
    private String filePath;
    //Constructor
    public Drawing(String name, LocalDate date, String filePath){
        this.name = name;
        this.date = date;
        this.filePath = filePath;
    }
    //Getters and Setters
    public String getName() {
        return name;
    }
    public void setName(String name){
        this.name = name;
    }
    public LocalDate getDate() {
        return date;
    }
    public void setDate(LocalDate date){
        this.date = date;
    }
    public String getFilePath(){
        return filePath;
    }
    public void setFilePath(String filePath){
        this.filePath = filePath;
    }
}


