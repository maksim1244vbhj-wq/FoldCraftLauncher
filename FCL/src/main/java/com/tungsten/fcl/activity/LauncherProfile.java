package com.tungsten.fcl.activity;

public class LauncherProfile {
    public String id;
    public String title;
    public String mcVersion;
    public String description;
    public String downloadUrl;

    public LauncherProfile(String id, String title, String mcVersion, String description, String downloadUrl) {
        this.id = id;
        this.title = title;
        this.mcVersion = mcVersion;
        this.description = description;
        this.downloadUrl = downloadUrl;
    }
}
