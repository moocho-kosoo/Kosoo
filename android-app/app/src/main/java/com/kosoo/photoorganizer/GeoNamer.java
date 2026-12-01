package com.kosoo.photoorganizer;

import android.content.Context;
import android.content.SharedPreferences;
import android.location.Address;
import android.location.Geocoder;
import android.os.Build;

import androidx.exifinterface.media.ExifInterface;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 사진 EXIF의 GPS 좌표를 읽고, 안드로이드 기본 Geocoder(한국어)로
 * "서울 성북구", "강원 강릉시", 해외는 "일본_도쿄" 형태의 지역명을 만든다.
 * Geocoder는 무료이지만 호출이 느리므로 0.01도 격자 단위로 결과를 캐시한다.
 */
public class GeoNamer {

    private static final String CACHE = "geo_cache";

    private final Context ctx;
    private final SharedPreferences cache;
    private final Map<String, String> memo = new HashMap<>();
    private final Map<String, Boolean> failedGrids = new HashMap<>();

    public GeoNamer(Context c) {
        this.ctx = c.getApplicationContext();
        this.cache = this.ctx.getSharedPreferences(CACHE, Context.MODE_PRIVATE);
    }

    /** EXIF에서 GPS를 읽어 PhotoItem에 채운다. */
    public void attachGps(PhotoItem item) {
        ExifInterface exif = null;
        InputStream in = null;
        try {
            if (PhotoIO.fileReadable(item.path)) {
                exif = new ExifInterface(item.path);
            } else {
                in = PhotoIO.openStream(ctx, item);
                exif = new ExifInterface(in);
            }
            double[] ll = exif.getLatLong();
            if (ll != null && ll.length >= 2) {
                double lat = ll[0];
                double lon = ll[1];
                if (Math.abs(lat) > 0.0001 || Math.abs(lon) > 0.0001) {
                    item.hasGps = true;
                    item.lat = lat;
                    item.lon = lon;
                }
            }
        } catch (Exception ignored) {
        } finally {
            try {
                if (in != null) in.close();
            } catch (Exception ignored) {
            }
        }
    }

    /**
     * 좌표 → 지역명. 캐시에 있으면 즉시 반환하고, 없으면 Geocoder를 호출한다.
     * 지오코딩 실패 시 좌표 격자명을 돌려주고, 그마저도 불가하면 null.
     */
    public String lookup(double lat, double lon) {
        String key = String.format(Locale.US, "%.2f,%.2f", lat, lon);
        String cached = memo.get(key);
        if (cached != null) return cached.isEmpty() ? null : cached;
        String stored = cache.getString(key, null);
        if (stored != null) {
            String value = "-".equals(stored) ? "" : stored;
            memo.put(key, value);
            return value.isEmpty() ? null : value;
        }

        String label = null;
        if (!failedGrids.containsKey(key)) {
            label = geocode(lat, lon);
            if (label == null) failedGrids.put(key, Boolean.TRUE);
        }
        if (label == null) {
            label = gridName(lat, lon);
        }

        memo.put(key, label);
        cache.edit().putString(key, label).apply();
        return label;
    }

    private String geocode(double lat, double lon) {
        try {
            if (!Geocoder.isPresent()) return null;
            Geocoder geocoder = new Geocoder(ctx, Locale.KOREAN);
            List<Address> list = geocoder.getFromLocation(lat, lon, 1);
            if (list == null || list.isEmpty()) return null;
            return buildLabel(list.get(0));
        } catch (Exception e) {
            return null;
        }
    }

    private String buildLabel(Address a) {
        if (a == null) return null;
        String cc = a.getCountryCode();
        if (cc == null) cc = "";

        if (!"KR".equalsIgnoreCase(cc)) {
            String country = a.getCountryName();
            if (country == null || country.trim().isEmpty()) country = cc;
            String city = firstNonEmpty(a.getLocality(), a.getSubAdminArea(), a.getAdminArea());
            String label = (city == null || city.trim().isEmpty())
                    ? country
                    : country + "_" + city;
            return sanitize(label.replace(' ', '_'));
        }

        String province = shortProvince(firstNonEmpty(a.getAdminArea(), a.getSubAdminArea(), a.getLocality()));
        String district = districtToken(a, province);
        if (district == null) {
            return sanitize(province == null ? "대한민국" : province);
        }
        if (province == null || province.equals(district)) return sanitize(district);
        return sanitize(province + " " + district);
    }

    private String districtToken(Address a, String province) {
        List<String> candidates = new ArrayList<>(Arrays.asList(
                a.getSubLocality(), a.getSubAdminArea(), a.getLocality(), a.getThoroughfare()));
        // 1순위: 시/군/구
        for (String c : candidates) {
            if (c == null) continue;
            String t = c.trim();
            if (t.isEmpty() || t.equals(province)) continue;
            if (shortProvince(t).equals(province)) continue;
            if (t.endsWith("시") || t.endsWith("군") || t.endsWith("구")) return t;
        }
        // 2순위: 동/읍/면
        for (String c : candidates) {
            if (c == null) continue;
            String t = c.trim();
            if (t.isEmpty() || t.equals(province)) continue;
            if (shortProvince(t).equals(province)) continue;
            if (t.endsWith("동") || t.endsWith("읍") || t.endsWith("면")) return t;
        }
        // 3순위: 그 밖의 동네 이름
        for (String c : candidates) {
            if (c == null) continue;
            String t = c.trim();
            if (t.isEmpty() || t.equals(province)) continue;
            if (shortProvince(t).equals(province)) continue;
            return t;
        }
        return null;
    }

    private static String firstNonEmpty(String... values) {
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) return v.trim();
        }
        return null;
    }

    /** "강원특별자치도" → "강원" 처럼 광역 단위를 짧게 줄인다. */
    public static String shortProvince(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty()) return null;
        String[][] map = {
                {"서울특별시", "서울"}, {"부산광역시", "부산"}, {"대구광역시", "대구"},
                {"인천광역시", "인천"}, {"광주광역시", "광주"}, {"대전광역시", "대전"},
                {"울산광역시", "울산"}, {"세종특별자치시", "세종"}, {"경기도", "경기"},
                {"강원특별자치도", "강원"}, {"강원도", "강원"}, {"충청북도", "충북"},
                {"충청남도", "충남"}, {"전북특별자치도", "전북"}, {"전라북도", "전북"},
                {"전라남도", "전남"}, {"경상북도", "경북"}, {"경상남도", "경남"},
                {"제주특별자치도", "제주"}, {"제주도", "제주"}
        };
        for (String[] pair : map) {
            if (s.equals(pair[0])) return pair[1];
        }
        if (s.length() > 2 && (s.endsWith("특별시") || s.endsWith("광역시"))) {
            return s.substring(0, s.length() - 3).trim();
        }
        if (s.length() > 2 && s.endsWith("특별자치도")) {
            return s.substring(0, s.length() - 5).trim();
        }
        if (s.endsWith("도") && s.length() <= 4) {
            return s.substring(0, s.length() - 1).trim();
        }
        return s;
    }

    /** 지오코딩을 못 했을 때 쓰는 좌표 격자 이름(0.1도 ≈ 위도 11km). */
    private static String gridName(double lat, double lon) {
        double rlat = Math.round(lat * 10) / 10.0;
        double rlon = Math.round(lon * 10) / 10.0;
        return String.format(Locale.US, "좌표_%.1f_%.1f", rlat, rlon);
    }

    /** 폴더 이름으로 쓸 수 없는 문자를 걸러낸다. */
    public static String sanitize(String s) {
        if (s == null) return "";
        String t = s.trim();
        t = t.replace('/', '_').replace('\\', '_').replace(':', '_')
                .replace('*', '_').replace('?', '_').replace('"', '_')
                .replace('<', '_').replace('>', '_').replace('|', '_')
                .replace('\n', ' ').replace('\r', ' ');
        while (t.contains("  ")) t = t.replace("  ", " ");
        t = t.trim();
        if (t.length() > 40) t = t.substring(0, 40).trim();
        if (t.isEmpty()) t = Constants.REGION_UNKNOWN;
        return t;
    }

    public void clearCache() {
        memo.clear();
        failedGrids.clear();
        if (Build.VERSION.SDK_INT >= 24) {
            cache.edit().clear().apply();
        }
    }
}
