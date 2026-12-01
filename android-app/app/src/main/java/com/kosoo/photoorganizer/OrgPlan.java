package com.kosoo.photoorganizer;

/**
 * 정리 폴더 경로 규칙.
 *
 * - 지역별 최상위 폴더 묶기 토글이 켜져 있고, 스캔된 사진에서 서로 다른 지역이 2곳 이상이면
 *   Pictures/사진정리/지역명/분류/ 로 정리한다. 예) Pictures/사진정리/강원 강릉시/풍경
 * - 지역이 하나뿐이거나 토글이 꺼져 있으면 Pictures/사진정리/분류/ (1단계)로 정리한다.
 * - 위치 정보가 없는 사진은 '위치미상' 폴더로 묶거나(토글), 분류 폴더에 바로 넣는다.
 */
public class OrgPlan {

    public final boolean regionTop;
    public final boolean unknownFolder;
    public final int distinctRegions;
    public final boolean regionTopActive;

    public OrgPlan(boolean regionTop, boolean unknownFolder, int distinctRegions) {
        this.regionTop = regionTop;
        this.unknownFolder = unknownFolder;
        this.distinctRegions = distinctRegions;
        this.regionTopActive = regionTop && distinctRegions >= 2;
    }

    public boolean hasRegion(PhotoItem item) {
        return item.region != null && !item.region.trim().isEmpty();
    }

    /** 상위 폴더(Pictures/사진정리) 기준 상대 경로를 돌려준다. */
    public String dirFor(PhotoItem item) {
        String category = GeoNamer.sanitize(item.category);
        if (regionTopActive && hasRegion(item)) {
            return GeoNamer.sanitize(item.region) + "/" + category;
        }
        if (regionTopActive && unknownFolder && !hasRegion(item)) {
            return Constants.REGION_UNKNOWN + "/" + category;
        }
        return category;
    }

    public String describe() {
        StringBuilder sb = new StringBuilder();
        if (regionTopActive) {
            sb.append("지역별 최상위 폴더로 묶습니다 (감지된 지역 ").append(distinctRegions).append("곳)");
        } else if (regionTop) {
            sb.append("감지된 지역이 1곳 이하라 지역 폴더 없이 분류 폴더에 바로 정리합니다");
        } else {
            sb.append("지역별 묶기 꺼짐 · 분류 폴더(인물, 풍경 등)에 바로 정리합니다");
        }
        if (regionTopActive && unknownFolder) {
            sb.append("\n위치 정보가 없는 사진(스크린샷 등)은 ").append(Constants.REGION_UNKNOWN).append(" 폴더로 모음");
        } else if (regionTopActive) {
            sb.append("\n위치 정보가 없는 사진은 지역 폴더 없이 분류 폴더에 바로 정리");
        }
        return sb.toString();
    }
}
