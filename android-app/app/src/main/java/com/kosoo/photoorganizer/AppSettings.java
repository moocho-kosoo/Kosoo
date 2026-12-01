package com.kosoo.photoorganizer;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.List;

/** 앱 설정 저장소. */
public class AppSettings {
    private static final String PREF = "settings";

    public static final String KEY_MOVE_MODE = "move_mode";
    public static final String KEY_REGION_TOP = "region_top";
    public static final String KEY_UNKNOWN_FOLDER = "unknown_folder";
    public static final String KEY_CUSTOM = "custom_folders";
    public static final String KEY_CAM = "scan_cam";
    public static final String KEY_SHOT = "scan_shot";
    public static final String KEY_PICTURES = "scan_pictures";
    public static final String KEY_DOWNLOAD = "scan_download";
    public static final String KEY_ALL = "scan_all";

    private final SharedPreferences sp;

   public AppSettings(Context c) {
        sp = c.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public boolean moveMode() {
        return sp.getBoolean(KEY_MOVE_MODE, true);
    }

    public void setMoveMode(boolean v) {
        sp.edit().putBoolean(KEY_MOVE_MODE, v).apply();
    }

    public boolean regionTop() {
        return sp.getBoolean(KEY_REGION_TOP, true);
    }

    public void setRegionTop(boolean v) {
        sp.edit().putBoolean(KEY_REGION_TOP, v).apply();
    }

    public boolean unknownFolder() {
        return sp.getBoolean(KEY_UNKNOWN_FOLDER, true);
    }

    public void setUnknownFolder(boolean v) {
        sp.edit().putBoolean(KEY_UNKNOWN_FOLDER, v).apply();
    }

    public boolean scanCam() {
        return sp.getBoolean(KEY_CAM, true);
    }

    public boolean scanShot() {
        return sp.getBoolean(KEY_SHOT, true);
    }

    public boolean scanPictures() {
        return sp.getBoolean(KEY_PICTURES, true);
    }

    public boolean scanDownload() {
        return sp.getBoolean(KEY_DOWNLOAD, true);
    }

    public boolean scanAll() {
        return sp.getBoolean(KEY_ALL, false);
    }

    public void setScanFlags(boolean cam, boolean shot, boolean pictures, boolean download, boolean all) {
        sp.edit()
                .putBoolean(KEY_CAM, cam)
                .putBoolean(KEY_SHOT, shot)
                .putBoolean(KEY_PICTURES, pictures)
                .putBoolean(KEY_DOWNLOAD, download)
                .putBoolean(KEY_ALL, all)
                .apply();
    }

    public List<CustomFolder> customFolders() {
        return CustomFolder.fromJson(sp.getString(KEY_CUSTOM, "[]"));
    }

    public void setCustomFolders(List<CustomFolder> folders) {
        sp.edit().putString(KEY_CUSTOM, CustomFolder.toJson(folders)).apply();
    }
}
