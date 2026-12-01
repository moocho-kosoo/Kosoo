package com.kosoo.photoorganizer;

import java.util.ArrayList;
import java.util.List;

/** 스캔된 사진 한 장의 상태. */
public class PhotoItem {
    public long id;
    public String path;        // 절대 경로(있으면)
    public String uri;         // content:// 주소
    public String relPath;     // 외부 저장소 기준 상대 경로 (예: DCIM/Camera/)
    public String name;
    public long dateTaken;

    public boolean hasGps = false;
    public double lat = 0;
    public double lon = 0;

    /** 확정된 지역명. 비어 있으면 위치 없음. */
    public String region = "";
    public boolean regionResolved = false;

    public String category = Constants.CAT_ETC;
    public boolean manual = false;
    public boolean moved = false;

    public List<String> labels = new ArrayList<>();
    public int faces = 0;
    public String ocr = "";

    public String regionOrUnknown() {
        return (region == null || region.trim().isEmpty()) ? Constants.REGION_UNKNOWN : region;
    }

    public String displayRegion() {
        return (region == null || region.trim().isEmpty()) ? "위치미상" : region;
    }
}
