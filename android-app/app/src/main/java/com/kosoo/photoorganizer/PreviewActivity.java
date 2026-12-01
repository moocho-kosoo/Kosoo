package com.kosoo.photoorganizer;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** 분류 결과 미리보기: 지역 > 분류 폴더별로 사진을 보고, 수동 변경 후 실제로 이동한다. */
public class PreviewActivity extends Activity {

    private String selectedRegion = Constants.REGION_ALL;
    private String selectedCategory = Constants.REGION_ALL;

    private LinearLayout rowRegions;
    private LinearLayout rowCategories;
    private TextView tvPlanSummary;
    private TextView tvMode;
    private TextView tvEmpty;
    private GridView grid;

    private PhotoAdapter adapter;
    private OrgPlan plan;
    private List<CustomFolder> custom;

    private volatile boolean running = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preview);

        rowRegions = findViewById(R.id.rowRegions);
        rowCategories = findViewById(R.id.rowCategories);
        tvPlanSummary = findViewById(R.id.tvPlanSummary);
        tvMode = findViewById(R.id.tvMode);
        tvEmpty = findViewById(R.id.tvEmpty);
        grid = findViewById(R.id.grid);

        custom = Session.settings != null ? Session.settings.customFolders() : new ArrayList<>();
        plan = Session.plan();

        adapter = new PhotoAdapter(this);
        grid.setAdapter(adapter);
        grid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                PhotoItem item = adapter.getItem(position);
                if (item != null) showEditDialog(item);
            }
        });

        findViewById(R.id.btnExecute).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmExecute();
            }
        });

        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Session.items != null) refresh();
    }

    // ---------- 화면 갱신 ----------

    private void refresh() {
        plan = Session.plan();

        List<PhotoItem> alive = new ArrayList<>();
        for (PhotoItem it : Session.items) {
            if (!it.moved) alive.add(it);
        }

        final Map<String, Integer> regionCounts = new LinkedHashMap<>();
        final Map<String, Integer> categoryCounts = new LinkedHashMap<>();
        for (PhotoItem it : alive) {
            String r = it.displayRegion();
            Integer rc = regionCounts.get(r);
            regionCounts.put(r, rc == null ? 1 : rc + 1);

            if (Constants.REGION_ALL.equals(selectedRegion) || r.equals(selectedRegion)) {
                Integer cc = categoryCounts.get(it.category);
                categoryCounts.put(it.category, cc == null ? 1 : cc + 1);
            }
        }
        if (!Constants.REGION_ALL.equals(selectedRegion) && !regionCounts.containsKey(selectedRegion)) {
            selectedRegion = Constants.REGION_ALL;
        }
        if (!Constants.REGION_ALL.equals(selectedCategory) && !categoryCounts.containsKey(selectedCategory)) {
            selectedCategory = Constants.REGION_ALL;
        }

        // 지역 칩
        rowRegions.removeAllViews();
        rowRegions.addView(makeChip("전체 " + alive.size(), Constants.REGION_ALL.equals(selectedRegion),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        selectedRegion = Constants.REGION_ALL;
                        selectedCategory = Constants.REGION_ALL;
                        refresh();
                    }
                }));

        List<String> regionNames = new ArrayList<>(regionCounts.keySet());
        Collections.sort(regionNames, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                Integer ca = regionCounts.get(a);
                Integer cb = regionCounts.get(b);
                return Integer.compare(cb == null ? 0 : cb, ca == null ? 0 : ca);
            }
        });
        for (final String region : regionNames) {
            rowRegions.addView(makeChip(region + " " + regionCounts.get(region), region.equals(selectedRegion),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            selectedRegion = region;
                            selectedCategory = Constants.REGION_ALL;
                            refresh();
                        }
                    }));
        }

        // 분류 칩
        rowCategories.removeAllViews();
        if (!Constants.REGION_ALL.equals(selectedRegion)) {
            int total = regionCounts.containsKey(selectedRegion) ? regionCounts.get(selectedRegion) : 0;
            rowCategories.addView(makeChip("전체 " + total, Constants.REGION_ALL.equals(selectedCategory),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            selectedCategory = Constants.REGION_ALL;
                            refresh();
                        }
                    }));
            List<String> cats = new ArrayList<>(categoryCounts.keySet());
            Collections.sort(cats, new Comparator<String>() {
                @Override
                public int compare(String a, String b) {
                    Integer ca = categoryCounts.get(a);
                    Integer cb = categoryCounts.get(b);
                    return Integer.compare(cb == null ? 0 : cb, ca == null ? 0 : ca);
                }
            });
            for (final String cat : cats) {
                rowCategories.addView(makeChip(cat + " " + categoryCounts.get(cat), cat.equals(selectedCategory),
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                selectedCategory = cat;
                                refresh();
                            }
                        }));
            }
        } else {
            rowCategories.addView(makeChip("지역을 고르면 폴더별로 볼 수 있습니다", true, null));
        }

        // 그리드
        List<PhotoItem> visible = new ArrayList<>();
        for (PhotoItem it : alive) {
            if (!Constants.REGION_ALL.equals(selectedRegion) && !it.displayRegion().equals(selectedRegion)) continue;
            if (!Constants.REGION_ALL.equals(selectedCategory) && !it.category.equals(selectedCategory)) continue;
            visible.add(it);
        }
        adapter.setData(visible, plan.regionTopActive);
        tvEmpty.setVisibility(visible.isEmpty() ? View.VISIBLE : View.GONE);

        String rootPath = "Pictures/" + Constants.ROOT_REL.substring(Constants.ROOT_REL.indexOf('/') + 1);
        tvPlanSummary.setText("저장 위치: " + rootPath + "/지역명/분류/\n" + plan.describe());

        tvMode.setText((Session.moveMode ? "이동" : "복사") + " 모드 · " + alive.size() + "장");
        findViewById(R.id.btnExecute).setEnabled(!alive.isEmpty() && !running);
    }

    private View makeChip(String label, boolean selected, View.OnClickListener listener) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(Typeface.DEFAULT, selected ? Typeface.BOLD : Typeface.NORMAL);
        tv.setTextColor(selected ? Color.WHITE : getResources().getColor(R.color.text_primary));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(getResources().getDisplayMetrics().density * 18);
        bg.setColor(selected ? getResources().getColor(R.color.brand)
                : getResources().getColor(R.color.chip_bg));
        bg.setStroke((int) getResources().getDisplayMetrics().density, 
                getResources().getColor(R.color.divider));
        tv.setBackground(bg);
        int padH = (int) (getResources().getDisplayMetrics().density * 12);
        int padV = (int) (getResources().getDisplayMetrics().density * 7);
        tv.setPadding(padH, padV, padH, padV);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = (int) (getResources().getDisplayMetrics().density * 6);
        tv.setLayoutParams(lp);
        if (listener != null) tv.setOnClickListener(listener);
        return tv;
    }

    // ---------- 수동 변경 ----------

    private void showEditDialog(final PhotoItem item) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (getResources().getDisplayMetrics().density * 18);
        box.setPadding(pad, pad, pad, pad);

        final TextView pathView = new TextView(this);
        pathView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        pathView.setTextColor(getResources().getColor(R.color.brand));
        pathView.setPadding(0, (int) (getResources().getDisplayMetrics().density * 6), 0, 0);

        TextView l1 = new TextView(this);
        l1.setText("지역 (최상위 폴더)");
        l1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        l1.setTextColor(getResources().getColor(R.color.text_secondary));

        final List<String> regionOptions = new ArrayList<>();
        for (PhotoItem it : Session.items) {
            String r = it.displayRegion();
            if (!regionOptions.contains(r)) regionOptions.add(r);
        }
        Collections.sort(regionOptions);
        if (!regionOptions.contains(Constants.REGION_UNKNOWN)) regionOptions.add(Constants.REGION_UNKNOWN);
        Spinner spRegion = new Spinner(this, Spinner.MODE_DROPDOWN);
        ArrayAdapter<String> regionAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, regionOptions);
        regionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRegion.setAdapter(regionAdapter);
        int idx = regionOptions.indexOf(item.displayRegion());
        if (idx >= 0) spRegion.setSelection(idx);

        TextView l2 = new TextView(this);
        l2.setText("분류 폴더");
        l2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        l2.setTextColor(getResources().getColor(R.color.text_secondary));
        l2.setPadding(0, (int) (getResources().getDisplayMetrics().density * 10), 0, 0);

        final List<String> catOptions = Constants.allCategories(custom);
        for (PhotoItem it : Session.items) {
            if (!catOptions.contains(it.category)) catOptions.add(it.category);
        }
        Spinner spCat = new Spinner(this, Spinner.MODE_DROPDOWN);
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, catOptions);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCat.setAdapter(catAdapter);
        int cidx = catOptions.indexOf(item.category);
        if (cidx >= 0) spCat.setSelection(cidx);

        final Runnable updatePath = new Runnable() {
            @Override
            public void run() {
                String region = (String) spRegion.getSelectedItem();
                String cat = (String) spCat.getSelectedItem();
                PhotoItem temp = new PhotoItem();
                temp.region = Constants.REGION_UNKNOWN.equals(region) ? "" : region;
                temp.category = cat;
                pathView.setText("→ Pictures/사진정리/" + plan.dirFor(temp));
            }
        };

        AdapterView.OnItemSelectedListener onChange = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updatePath.run();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                updatePath.run();
            }
        };
        spRegion.setOnItemSelectedListener(onChange);
        spCat.setOnItemSelectedListener(onChange);

        box.addView(l1);
        box.addView(spRegion);
        box.addView(l2);
        box.addView(spCat);
        box.addView(pathView);
        updatePath.run();

        new AlertDialog.Builder(this)
                .setTitle(item.name)
                .setView(box)
                .setNegativeButton("취소", null)
                .setPositiveButton("적용", (dialog, which) -> {
                    String region = (String) spRegion.getSelectedItem();
                    String cat = (String) spCat.getSelectedItem();
                    item.region = Constants.REGION_UNKNOWN.equals(region) ? "" : region;
                    item.category = cat;
                    item.manual = true;
                    recomputeRegions();
                    refresh();
                })
                .show();
    }

    /** 수동 변경 뒤 최상위 지역 폴더를 쓸지 다시 계산한다. */
    private void recomputeRegions() {
        Map<String, Integer> regions = new LinkedHashMap<>();
        for (PhotoItem it : Session.items) {
            if (it.moved) continue;
            if (it.region != null && !it.region.trim().isEmpty()) {
                Integer c = regions.get(it.region);
                regions.put(it.region, c == null ? 1 : c + 1);
            }
        }
        Session.distinctRegions = regions.size();
    }

    // ---------- 실제 이동 ----------

    private void confirmExecute() {
        final List<PhotoItem> targets = new ArrayList<>();
        for (PhotoItem it : Session.items) {
            if (!it.moved) targets.add(it);
        }
        if (targets.isEmpty()) {
            Toast.makeText(this, "옮길 사진이 없습니다.", Toast.LENGTH_SHORT).show();
            return;
        }
        String rootPath = "Pictures/" + Constants.ROOT_REL.substring(Constants.ROOT_REL.indexOf('/') + 1);
        String msg = (Session.moveMode ? "이동" : "복사") + "할 사진: " + targets.size() + "장\n\n"
                + "저장 위치: " + rootPath + "\n"
                + plan.describe()
                + "\n\n이 작업은 되돌리기(이동 모드)로 복구할 수 있습니다.";
        new AlertDialog.Builder(this)
                .setTitle("정리를 실행할까요?")
                .setMessage(msg)
                .setNegativeButton("취소", null)
                .setPositiveButton("실행", (dialog, which) -> execute())
                .show();
    }

    private void execute() {
        running = true;
        final List<PhotoItem> targets = new ArrayList<>();
        for (PhotoItem it : Session.items) {
            if (!it.moved) targets.add(it);
        }
        final ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage("정리하는 중…");
        pd.setCancelable(false);
        pd.show();

        final boolean moveMode = Session.moveMode;
        new Thread(new Runnable() {
            @Override
            public void run() {
                final MoveEngine.Result result = MoveEngine.run(PreviewActivity.this, targets, plan,
                        moveMode, new MoveEngine.Progress() {
                            @Override
                            public void onProgress(final int done, final int total, final String target) {
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (!isFinishing()) {
                                            pd.setMessage("정리하는 중… " + done + "/" + total);
                                        }
                                    }
                                });
                            }
                        });

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        running = false;
                        pd.dismiss();
                        refresh();
                        StringBuilder msg = new StringBuilder(result.message).append("\n\n");
                        for (Map.Entry<String, Integer> e : result.folders.entrySet()) {
                            msg.append("· ").append(e.getKey()).append(" : ").append(e.getValue()).append("장\n");
                        }
                        if (!result.errors.isEmpty()) {
                            msg.append("\n[옮기지 못한 사진]\n");
                            for (String err : result.errors) msg.append("· ").append(err).append("\n");
                            if (result.errors.size() >= 40) msg.append("· (이하 생략)\n");
                        }
                        new AlertDialog.Builder(PreviewActivity.this)
                                .setTitle("정리 완료")
                                .setMessage(msg.toString().trim())
                                .setPositiveButton("확인", null)
                                .show();
                    }
                });
            }
        }).start();
    }
}
