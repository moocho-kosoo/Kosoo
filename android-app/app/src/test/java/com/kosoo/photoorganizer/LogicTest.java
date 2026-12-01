package com.kosoo.photoorganizer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** 화면을 띄우지 않고 순수 로직(분류 점수·폴더 경로 규칙)을 검증한다. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class LogicTest {

    private PhotoItem photo(String region, String category) {
        PhotoItem it = new PhotoItem();
        it.name = "IMG_0001.jpg";
        it.region = region;
        it.category = category;
        return it;
    }

    @Test
    public void facePhotoGoesToPerson() {
        PhotoItem it = photo("서울 성북구", Constants.CAT_ETC);
        it.faces = 2;
        it.labels = new ArrayList<>(Arrays.asList("Sky", "Photograph"));
        Scoring.apply(it, new ArrayList<CustomFolder>());
        assertEquals(Constants.CAT_PERSON, it.category);
    }

    @Test
    public void foodLabelGoesToFood() {
        PhotoItem it = photo("", Constants.CAT_ETC);
        it.labels = new ArrayList<>(Arrays.asList("Food", "Dish", "Cuisine"));
        Scoring.apply(it, new ArrayList<CustomFolder>());
        assertEquals(Constants.CAT_FOOD, it.category);
    }

    @Test
    public void screenshotGoesToDocument() {
        PhotoItem it = photo("", Constants.CAT_ETC);
        it.name = "Screenshot_2026-11-30-1.png";
        Scoring.apply(it, new ArrayList<CustomFolder>());
        assertEquals(Constants.CAT_DOCUMENT, it.category);
    }

    @Test
    public void customKeywordWins() {
        PhotoItem it = photo("", Constants.CAT_ETC);
        it.labels = new ArrayList<>(Arrays.asList("Paper", "Receipt"));
        List<CustomFolder> custom = new ArrayList<>();
        custom.add(new CustomFolder("영수증", new ArrayList<>(Arrays.asList("receipt"))));
        Scoring.apply(it, custom);
        assertEquals("영수증", it.category);
    }

    @Test
    public void noSignalGoesToEtc() {
        PhotoItem it = photo("", Constants.CAT_ETC);
        Scoring.apply(it, new ArrayList<CustomFolder>());
        assertEquals(Constants.CAT_ETC, it.category);
    }

    @Test
    public void regionTopUsedWhenTwoRegions() {
        OrgPlan plan = new OrgPlan(true, true, 2);
        assertTrue(plan.regionTopActive);
        assertEquals("강원 강릉시/풍경", plan.dirFor(photo("강원 강릉시", Constants.CAT_LANDSCAPE)));
        assertEquals("서울 성북구/인물", plan.dirFor(photo("서울 성북구", Constants.CAT_PERSON)));
        assertEquals("위치미상/문서_캡처", plan.dirFor(photo("", Constants.CAT_DOCUMENT)));
    }

    @Test
    public void singleRegionFallsBackToOneLevel() {
        OrgPlan plan = new OrgPlan(true, true, 1);
        assertEquals("풍경", plan.dirFor(photo("강원 강릉시", Constants.CAT_LANDSCAPE)));
    }

    @Test
    public void toggleOffFallsBackToOneLevel() {
        OrgPlan plan = new OrgPlan(false, true, 5);
        assertEquals("인물", plan.dirFor(photo("서울 성북구", Constants.CAT_PERSON)));
    }

    @Test
    public void unknownPhotosWithoutFolderGoToCategory() {
        OrgPlan plan = new OrgPlan(true, false, 3);
        assertEquals("기타", plan.dirFor(photo("", Constants.CAT_ETC)));
        assertEquals("부산 수영구/풍경", plan.dirFor(photo("부산 수영구", Constants.CAT_LANDSCAPE)));
    }

    @Test
    public void regionNameIsSanitized() {
        assertEquals("서울 성북구", GeoNamer.sanitize("서울 성북구"));
        assertEquals("a_b", GeoNamer.sanitize("a/b"));
        assertNotNull(GeoNamer.sanitize(null));
    }

    @Test
    public void provinceIsShortened() {
        assertEquals("서울", GeoNamer.shortProvince("서울특별시"));
        assertEquals("강원", GeoNamer.shortProvince("강원특별자치도"));
        assertEquals("경기", GeoNamer.shortProvince("경기도"));
        assertEquals("제주", GeoNamer.shortProvince("제주특별자치도"));
    }
}
