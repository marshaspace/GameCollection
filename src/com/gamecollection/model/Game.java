package com.gamecollection.model;

public class Game extends BaseEntity {

    private String gameName;
    private Platform platform;
    private String genre;
    private String status; // "Tamat" atau "Belum"
    private double rating; // 0.0 - 10.0

    public Game() {
        super();
    }

    public Game(int id, String gameName, Platform platform, String genre, String status, double rating) {
        super(id);
        this.gameName = gameName;
        this.platform = platform;
        this.genre = genre;
        this.status = status;
        this.rating = rating;
    }

    public Game(String gameName, Platform platform, String genre, String status, double rating) {
        super();
        this.gameName = gameName;
        this.platform = platform;
        this.genre = genre;
        this.status = status;
        this.rating = rating;
    }

    public String getGameName() {
        return gameName;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    public Platform getPlatform() {
        return platform;
    }

    public void setPlatform(Platform platform) {
        this.platform = platform;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    @Override
    public String getDisplayInfo() {
        String platformName = (platform != null) ? platform.getPlatformName() : "-";
        return String.format("%s [%s] - Genre: %s | Status: %s | Rating: %.1f",
                gameName, platformName, genre, status, rating);
    }

    @Override
    public String toString() {
        return gameName;
    }
}