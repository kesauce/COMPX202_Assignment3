package com.example.compx242_a3;

public class PlaceData {
    public String title;
    public String data;
    public double rating;
    public int ratingCount;

    public PlaceData(String title, String data) {
        this.title = title;
        this.data = data;
    }

    public PlaceData(String title, double rating, int ratingCount) {
        this.title = title;
        this.rating = rating;
        this.ratingCount = ratingCount;
    }
}
