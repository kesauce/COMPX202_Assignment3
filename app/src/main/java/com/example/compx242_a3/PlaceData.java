package com.example.compx242_a3;

public class PlaceData {
    public RowType type;
    public String title;
    public String data;
    public double rating;
    public int ratingCount;

    public PlaceData(String title, String data, RowType type) {
        this.title = title;
        this.data = data;
        this.type = type;
    }

    public PlaceData(String title, double rating, int ratingCount, RowType type) {
        this.title = title;
        this.rating = rating;
        this.ratingCount = ratingCount;
        this.type = type;
    }
}
