package com.axion.ffpanel;

public class Native {

    static {
        System.loadLibrary("ffmod");
    }

    public static native void load();

    public static native void applyConfig(String json);

    public static native String computeEsp(String json);
}
