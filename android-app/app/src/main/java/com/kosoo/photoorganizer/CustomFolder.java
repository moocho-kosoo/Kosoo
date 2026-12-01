package com.kosoo.photoorganizer;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** 사용자 정의 폴더: 폴더 이름 + 매칭 키워드. */
public class CustomFolder {
    public String name;
    public List<String> keywords = new ArrayList<>();
    /** 이 폴더가 기본 6종 중 하나를 확장한 것인지(이름이 같은 경우). */
    public boolean baseCategory = false;

    public CustomFolder(String name, List<String> keywords) {
        this.name = name;
        this.keywords = keywords;
        for (String c : Constants.DEFAULT_CATEGORIES) {
            if (c.equals(name)) baseCategory = true;
        }
    }

    public static String toJson(List<CustomFolder> folders) {
        JSONArray arr = new JSONArray();
        try {
            for (CustomFolder f : folders) {
                JSONObject o = new JSONObject();
                o.put("name", f.name);
                JSONArray k = new JSONArray();
                for (String s : f.keywords) k.put(s);
                o.put("keywords", k);
                arr.put(o);
            }
        } catch (JSONException ignored) {
        }
        return arr.toString();
    }

    public static List<CustomFolder> fromJson(String json) {
        List<CustomFolder> out = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                String name = o.optString("name", "").trim();
                if (name.isEmpty()) continue;
                List<String> kws = new ArrayList<>();
                JSONArray k = o.optJSONArray("keywords");
                if (k != null) {
                    for (int j = 0; j < k.length(); j++) {
                        String s = k.optString(j, "").trim();
                        if (!s.isEmpty()) kws.add(s.toLowerCase());
                    }
                }
                out.add(new CustomFolder(name, kws));
            }
        } catch (JSONException ignored) {
        }
        return out;
    }

    public static List<String> splitKeywords(String raw) {
        List<String> out = new ArrayList<>();
        if (raw == null) return out;
        for (String s : raw.split("[,，\\s]+")) {
            String t = s.trim().toLowerCase();
            if (!t.isEmpty() && !out.contains(t)) out.add(t);
        }
        return out;
    }
}
