package com.tungsten.fcl.activity;

import java.util.ArrayList;
import java.util.List;

public class VisualProfilesData {

    public static List<LauncherProfile> getVisualPacks() {
        List<LauncherProfile> list = new ArrayList<>();

        list.add(new LauncherProfile("MONOTON", "MONOTON", "1.16.5", "", ""));
        list.add(new LauncherProfile("DIMASIK", "DIMASIK", "1.16.5", "", ""));
        list.add(new LauncherProfile("DELTA", "DELTA", "1.16.5", "", ""));
        list.add(new LauncherProfile("ENERGY", "ENERGY", "1.16.5", "", ""));

        return list;
    }
}
