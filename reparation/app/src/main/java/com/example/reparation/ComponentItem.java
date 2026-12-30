package com.example.reparation;

public final class ComponentItem {
    public final String packageName;
    public final String className;
    public int applicationState = -1;
    public int componentState = -1;
    public String error;
    public boolean selected;

    public ComponentItem(String packageName, String className) {
        this.packageName = packageName;
        this.className = className;
    }

    public String target() {
        return packageName + "/" + className;
    }
}
