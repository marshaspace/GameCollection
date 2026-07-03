package com.gamecollection.model;

public class Platform extends BaseEntity {

    private String platformName;

    public Platform() {
        super();
    }

    public Platform(int id, String platformName) {
        super(id);
        this.platformName = platformName;
    }

    public Platform(String platformName) {
        super();
        this.platformName = platformName;
    }

    public String getPlatformName() {
        return platformName;
    }

    public void setPlatformName(String platformName) {
        this.platformName = platformName;
    }

    @Override
    public String getDisplayInfo() {
        return "Platform: " + platformName;
    }

    @Override
    public String toString() {
        return platformName;
    }
}