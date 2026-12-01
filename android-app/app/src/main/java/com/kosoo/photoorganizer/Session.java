package com.kosoo.photoorganizer;

import java.util.ArrayList;
import java.util.List;

/** 스캔 결과를 화면 간에 넘기는 간단한 보관소(같은 프로세스 안에서만 사용). */
public final class Session {
    public static List<PhotoItem> items = new ArrayList<>();
    public static AppSettings settings;
    public static boolean moveMode = true;
    public static boolean regionTop = true;
    public static boolean unknownFolder = true;
    public static int distinctRegions = 0;

    public static void clear() {
        items = new ArrayList<>();
        distinctRegions = 0;
    }

    public static OrgPlan plan() {
        return new OrgPlan(regionTop, unknownFolder, distinctRegions);
    }

    private Session() {
    }
}
