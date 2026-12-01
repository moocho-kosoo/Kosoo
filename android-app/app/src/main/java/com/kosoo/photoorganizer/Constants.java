package com.kosoo.photoorganizer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 앱 전역 상수: 기본 분류 폴더 6종과 키워드 사전.
 */
public final class Constants {

    public static final String CAT_PERSON = "인물";
    public static final String CAT_LANDSCAPE = "풍경";
    public static final String CAT_FOOD = "음식";
    public static final String CAT_ANIMAL = "동물";
    public static final String CAT_DOCUMENT = "문서_캡처";
    public static final String CAT_ETC = "기타";

    /** 분류 우선순위(동점일 때 앞쪽이 이긴다). */
    public static final String[] CATEGORY_ORDER = {
            CAT_PERSON, CAT_DOCUMENT, CAT_FOOD, CAT_ANIMAL, CAT_LANDSCAPE, CAT_ETC
    };

    public static final String[] DEFAULT_CATEGORIES = {
            CAT_PERSON, CAT_LANDSCAPE, CAT_FOOD, CAT_ANIMAL, CAT_DOCUMENT, CAT_ETC
    };

    public static final String REGION_UNKNOWN = "위치미상";
    public static final String REGION_ALL = "전체";

    /** 사진을 모아 두는 상위 폴더(외부 저장소 기준 상대 경로). */
    public static final String ROOT_REL = "Pictures/사진정리";

    private static final Map<String, String[]> KEYWORDS = new LinkedHashMap<>();

    static {
        KEYWORDS.put(CAT_PERSON, new String[]{
                "person", "people", "human", "face", "selfie", "portrait", "smile", "smiling",
                "child", "kid", "baby", "man", "woman", "boy", "girl", "family", "friend",
                "crowd", "audience", "wedding", "bride", "groom", "soldier", "police",
                "인물", "사람", "얼굴", "셀카", "가족", "친구", "아이", "아기", "웨딩", "단체"
        });
        KEYWORDS.put(CAT_LANDSCAPE, new String[]{
                "sky", "cloud", "clouds", "sunset", "sunrise", "dusk", "dawn", "horizon",
                "mountain", "mountains", "hill", "valley", "beach", "sea", "ocean", "coast",
                "shore", "wave", "waves", "lake", "river", "stream", "waterfall", "forest",
                "tree", "trees", "grass", "flower", "flowers", "garden", "park", "nature",
                "landscape", "scenery", "snow", "rain", "fog", "island", "field", "rock",
                "cliff", "desert", "canyon", "cityscape", "skyline", "bridge", "harbor",
                "풍경", "바다", "하늘", "산", "강", "호수", "해변", "노을", "일몰", "일출",
                "숲", "나무", "꽃", "공원", "자연", "섬", "설경", "바위", "도시", "야경"
        });
        KEYWORDS.put(CAT_FOOD, new String[]{
                "food", "dish", "cuisine", "meal", "lunch", "dinner", "breakfast", "snack",
                "dessert", "cake", "bread", "pastry", "cookie", "pizza", "burger", "sandwich",
                "noodle", "noodles", "ramen", "rice", "sushi", "soup", "stew", "salad",
                "meat", "steak", "chicken", "seafood", "fruit", "vegetable",
                "coffee", "latte", "tea", "drink", "beverage", "juice", "beer", "wine",
                "restaurant", "cafe", "table", "plate", "bowl", "cooking", "barbecue", "bbq",
                "음식", "요리", "식사", "밥", "국", "찌개", "고기", "삼겹살", "회", "초밥",
                "라면", "떡", "빵", "케이크", "과일", "채소", "커피", "술", "맥주", "식당"
        });
        KEYWORDS.put(CAT_ANIMAL, new String[]{
                "animal", "dog", "puppy", "cat", "kitten", "pet", "bird", "fish", "insect",
                "butterfly", "horse", "cow", "pig", "sheep", "goat", "rabbit", "hamster",
                "wildlife", "mammal", "reptile", "snake", "frog", "duck", "crow",
                "seagull", "zoo", "aquarium",
                "동물", "강아지", "개", "고양이", "새", "물고기", "곤충", "나비", "말", "소",
                "돼지", "양", "토끼", "반려", "야생", "수족관", "동물원"
        });
        KEYWORDS.put(CAT_DOCUMENT, new String[]{
                "text", "document", "paper", "page", "letter", "receipt", "invoice", "form",
                "contract", "certificate", "card", "business card", "id card", "menu", "ticket",
                "book", "newspaper", "magazine", "screenshot", "number", "handwriting",
                "signature", "font", "poster", "sign", "label", "whiteboard", "note",
                "문서", "종이", "영수증", "계약서", "증명서", "명함", "메뉴", "티켓", "책",
                "신문", "잡지", "캡처", "스크린샷", "글자", "손글씨", "서명", "안내문", "포스터"
        });
    }

    public static String[] keywordsOf(String category) {
        String[] k = KEYWORDS.get(category);
        return k == null ? new String[0] : k;
    }

    /** 사용자가 추가한 커스텀 폴더 이름까지 포함한 전체 폴더 목록. */
    public static List<String> allCategories(List<CustomFolder> custom) {
        List<String> list = new ArrayList<>();
        for (String c : DEFAULT_CATEGORIES) list.add(c);
        if (custom != null) {
            for (CustomFolder f : custom) {
                if (!list.contains(f.name)) list.add(f.name);
            }
        }
        return list;
    }

    private Constants() {
    }
}
