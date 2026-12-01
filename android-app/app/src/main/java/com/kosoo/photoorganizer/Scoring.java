package com.kosoo.photoorganizer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ML Kit 결과(얼굴 수, 이미지 라벨, 인식 글자)를 6개 기본 폴더 점수로 환산해
 * 가장 점수가 높은 폴더를 고른다. 사용자가 추가한 커스텀 폴더가 있으면 우선한다.
 */
public final class Scoring {

    public static void apply(PhotoItem item, List<CustomFolder> customFolders) {
        Map<String, Double> scores = new LinkedHashMap<>();
        for (String c : Constants.CATEGORY_ORDER) scores.put(c, 0.0);

        // 1) 얼굴이 잡히면 '인물'
        if (item.faces > 0) {
            add(scores, Constants.CAT_PERSON, 2.6 + Math.min(item.faces, 3) * 0.3);
        }

        // 2) 스크린샷/캡처 파일명은 '문서_캡처'
        String nameLower = item.name == null ? "" : item.name.toLowerCase();
        String relLower = item.relPath == null ? "" : item.relPath.toLowerCase();
        if (nameLower.contains("screenshot") || nameLower.contains("스크린샷")
                || nameLower.contains("capture") || relLower.contains("screenshot")) {
            add(scores, Constants.CAT_DOCUMENT, 3.2);
        }

        // 3) 이미지 라벨 키워드 매칭
        List<String> labelTexts = new ArrayList<>();
        if (item.labels != null) {
            for (String l : item.labels) {
                if (l == null) continue;
                String lower = l.toLowerCase().trim();
                if (!lower.isEmpty()) labelTexts.add(lower);
            }
        }
        for (String label : labelTexts) {
            for (String cat : Constants.CATEGORY_ORDER) {
                for (String kw : Constants.keywordsOf(cat)) {
                    if (label.equals(kw)) {
                        add(scores, cat, 1.6);
                        break;
                    } else if (label.contains(kw)) {
                        add(scores, cat, 1.0);
                    }
                }
            }
        }

        // 4) 글자가 많이 읽히면 '문서_캡처'
        String ocr = item.ocr == null ? "" : item.ocr.trim();
        int ocrLen = ocr.replaceAll("\\s", "").length();
        if (ocrLen >= 12 && item.faces == 0) {
            add(scores, Constants.CAT_DOCUMENT, Math.min(2.6, 0.7 + ocrLen / 150.0));
        }

        // 5) 사용자 커스텀 폴더 — 라벨/글자에 키워드가 있으면 우선 적용
        if (customFolders != null && !customFolders.isEmpty()) {
            String haystack = String.join(" ", labelTexts) + " " + ocr.toLowerCase();
            String bestCustom = null;
            double bestCustomScore = 0;
            for (CustomFolder f : customFolders) {
                double s = 0;
                for (String kw : f.keywords) {
                    if (!kw.isEmpty() && haystack.contains(kw)) s += 1.5;
                }
                if (f.baseCategory) {
                    // 기본 폴더에 키워드를 더한 경우: 해당 기본 폴더 점수에 합산
                    add(scores, f.name, s);
                } else if (s > bestCustomScore) {
                    bestCustomScore = s;
                    bestCustom = f.name;
                }
            }
            if (bestCustom != null && bestCustomScore >= 1.5) {
                item.category = bestCustom;
                return;
            }
        }

        // 6) 최고 점수 선택 (0.9 미만이면 기타)
        double best = 0.9;
        String bestCat = Constants.CAT_ETC;
        for (String cat : Constants.CATEGORY_ORDER) {
            double s = scores.containsKey(cat) ? scores.get(cat) : 0.0;
            if (s > best) {
                best = s;
                bestCat = cat;
            }
        }
        item.category = bestCat;
    }

    private static void add(Map<String, Double> scores, String cat, double value) {
        Double cur = scores.get(cat);
        scores.put(cat, (cur == null ? 0.0 : cur) + value);
    }

    private Scoring() {
    }
}
