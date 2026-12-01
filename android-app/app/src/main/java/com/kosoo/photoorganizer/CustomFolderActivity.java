package com.kosoo.photoorganizer;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/** 커스텀 폴더(이름 + 매칭 키워드) 관리 화면. */
public class CustomFolderActivity extends Activity {

    private AppSettings settings;
    private EditText etName;
    private EditText etKeywords;
    private LinearLayout listCustom;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_folder);

        settings = new AppSettings(this);
        etName = findViewById(R.id.etName);
        etKeywords = findViewById(R.id.etKeywords);
        listCustom = findViewById(R.id.listCustom);

        Button btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addFolder();
            }
        });

        renderList();
    }

    private void addFolder() {
        String name = etName.getText().toString().trim();
        List<String> keywords = CustomFolder.splitKeywords(etKeywords.getText().toString().trim());
        if (name.isEmpty()) {
            Toast.makeText(this, "폴더 이름을 입력해 주세요.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (keywords.isEmpty()) {
            Toast.makeText(this, "매칭 키워드를 하나 이상 입력해 주세요.", Toast.LENGTH_SHORT).show();
            return;
        }
        name = GeoNamer.sanitize(name);

        List<CustomFolder> folders = settings.customFolders();
        for (int i = 0; i < folders.size(); i++) {
            if (folders.get(i).name.equals(name)) {
                CustomFolder merged = folders.get(i);
                for (String kw : keywords) {
                    if (!merged.keywords.contains(kw)) merged.keywords.add(kw);
                }
                settings.setCustomFolders(folders);
                // CustomFolder 는 참조로 수정되지만 JSON 재기록을 위해 다시 저장
                etName.setText("");
                etKeywords.setText("");
                renderList();
                Toast.makeText(this, "'" + name + "' 폴더에 키워드를 추가했습니다.", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        folders.add(new CustomFolder(name, keywords));
        settings.setCustomFolders(folders);
        etName.setText("");
        etKeywords.setText("");
        renderList();
        Toast.makeText(this, "'" + name + "' 폴더를 추가했습니다.", Toast.LENGTH_SHORT).show();
    }

    private void renderList() {
        listCustom.removeAllViews();
        List<CustomFolder> folders = settings.customFolders();
        if (folders.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("등록된 커스텀 폴더가 없습니다.\n예) 폴더 이름 '영수증', 키워드 'receipt, 영수증, invoice'");
            tv.setTextColor(getResources().getColor(R.color.text_secondary));
            tv.setTextSize(13);
            listCustom.addView(tv);
            return;
        }
        for (int i = 0; i < folders.size(); i++) {
            final int index = i;
            final CustomFolder f = folders.get(i);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            int pad = (int) (getResources().getDisplayMetrics().density * 8);
            row.setPadding(0, pad, 0, pad);

            TextView tv = new TextView(this);
            tv.setText(f.name + "\n" + String.join(", ", f.keywords)
                    + (f.baseCategory ? "  (기본 폴더 키워드 추가)" : ""));
            tv.setTextSize(13);
            tv.setTextColor(getResources().getColor(R.color.text_primary));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            tv.setLayoutParams(lp);
            row.addView(tv);

            Button del = new Button(this, null, android.R.attr.borderlessButtonStyle);
            del.setText("삭제");
            del.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    List<CustomFolder> now = settings.customFolders();
                    if (index < now.size()) {
                        now.remove(index);
                        settings.setCustomFolders(now);
                        renderList();
                    }
                }
            });
            row.addView(del);

            View divider = new View(this);
            divider.setBackgroundColor(getResources().getColor(R.color.divider));
            divider.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 1));

            listCustom.addView(row);
            listCustom.addView(divider);
        }
    }
}
