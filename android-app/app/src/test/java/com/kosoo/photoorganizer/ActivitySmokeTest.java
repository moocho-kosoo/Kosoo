package com.kosoo.photoorganizer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

import android.widget.GridView;
import android.widget.TextView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import java.util.ArrayList;

/** 화면(레이아웃)이 실제로 열리는지 확인하는 스모크 테스트. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class ActivitySmokeTest {

    @Test
    public void mainActivityLaunches() {
        ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class).setup();
        MainActivity activity = controller.get();
        assertNotNull(activity.findViewById(R.id.btnScan));
        assertNotNull(activity.findViewById(R.id.tvPermStatus));
        assertNotNull(activity.findViewById(R.id.swRegionTop));
        controller.pause().stop().destroy();
    }

    @Test
    public void previewActivityShowsSamples() {
        Session.clear();
        Session.regionTop = true;
        Session.unknownFolder = true;
        Session.moveMode = true;
        Session.distinctRegions = 2;

        PhotoItem a = new PhotoItem();
        a.name = "a.jpg";
        a.path = "/nonexistent/a.jpg";
        a.region = "강원 강릉시";
        a.category = Constants.CAT_LANDSCAPE;
        PhotoItem b = new PhotoItem();
        b.name = "b.jpg";
        b.path = "/nonexistent/b.jpg";
        b.region = "서울 성북구";
        b.category = Constants.CAT_PERSON;
        PhotoItem c = new PhotoItem();
        c.name = "c.png";
        c.path = "/nonexistent/c.png";
        c.category = Constants.CAT_DOCUMENT;

        ArrayList<PhotoItem> items = new ArrayList<>();
        items.add(a);
        items.add(b);
        items.add(c);
        Session.items = items;

        ActivityController<PreviewActivity> controller =
                Robolectric.buildActivity(PreviewActivity.class).setup();
        PreviewActivity activity = controller.get();
        GridView grid = activity.findViewById(R.id.grid);
        assertNotNull(grid);
        assertEquals(3, grid.getAdapter().getCount());
        assertSame(Session.items, items);
        controller.pause().stop().destroy();
    }

    @Test
    public void customFolderActivityLaunches() {
        ActivityController<CustomFolderActivity> controller =
                Robolectric.buildActivity(CustomFolderActivity.class).setup();
        CustomFolderActivity activity = controller.get();
        assertNotNull(activity.findViewById(R.id.btnAdd));
        assertNotNull(activity.findViewById(R.id.listCustom));
        controller.pause().stop().destroy();
    }

    @Test
    public void planShowsRegionSummary() {
        OrgPlan plan = new OrgPlan(true, true, 2);
        String text = plan.describe();
        assertNotNull(text);
    }
}
