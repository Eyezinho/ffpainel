package com.axion.ffpanel;

import org.json.JSONObject;

public class PanelState {

    public volatile boolean aimbot;
    public volatile boolean silent;
    public volatile boolean magic;
    public volatile boolean norecoil;
    public volatile boolean nospread;

    public volatile boolean espbox;
    public volatile boolean espskel;
    public volatile boolean esphealth;
    public volatile boolean espname;
    public volatile boolean espdist;
    public volatile boolean vischeck;
    public volatile boolean radar;

    public volatile boolean speed;
    public volatile boolean antiflash;
    public volatile boolean antiafk;
    public volatile boolean fastreload;

    public volatile float fov = 180f;
    public volatile float smooth = 1f;
    public volatile float maxdist = 200f;
    public volatile float speedmul = 1f;

    public void apply(JSONObject o) {
        if (o == null) {
            return;
        }
        aimbot = o.optBoolean("aimbot", aimbot);
        silent = o.optBoolean("silent", silent);
        magic = o.optBoolean("magic", magic);
        norecoil = o.optBoolean("norecoil", norecoil);
        nospread = o.optBoolean("nospread", nospread);

        espbox = o.optBoolean("espbox", espbox);
        espskel = o.optBoolean("espskel", espskel);
        esphealth = o.optBoolean("esphealth", esphealth);
        espname = o.optBoolean("espname", espname);
        espdist = o.optBoolean("espdist", espdist);
        vischeck = o.optBoolean("vischeck", vischeck);
        radar = o.optBoolean("radar", radar);

        speed = o.optBoolean("speed", speed);
        antiflash = o.optBoolean("antiflash", antiflash);
        antiafk = o.optBoolean("antiafk", antiafk);
        fastreload = o.optBoolean("fastreload", fastreload);

        fov = (float) o.optDouble("fov", fov);
        smooth = (float) o.optDouble("smooth", smooth);
        maxdist = (float) o.optDouble("maxdist", maxdist);
        speedmul = (float) o.optDouble("speedmul", speedmul);
    }

    public boolean espActive() {
        return espbox || espskel || esphealth || espname || espdist;
    }

    public boolean aimActive() {
        return aimbot || silent || magic;
    }

    public String toJson() {
        try {
            JSONObject o = new JSONObject();
            o.put("aimbot", aimbot);
            o.put("silent", silent);
            o.put("magic", magic);
            o.put("norecoil", norecoil);
            o.put("nospread", nospread);
            o.put("espbox", espbox);
            o.put("espskel", espskel);
            o.put("esphealth", esphealth);
            o.put("espname", espname);
            o.put("espdist", espdist);
            o.put("vischeck", vischeck);
            o.put("radar", radar);
            o.put("speed", speed);
            o.put("antiflash", antiflash);
            o.put("antiafk", antiafk);
            o.put("fastreload", fastreload);
            o.put("fov", fov);
            o.put("smooth", smooth);
            o.put("maxdist", maxdist);
            o.put("speedmul", speedmul);
            return o.toString();
        } catch (Exception e) {
            return "{}";
        }
    }
}
