package com.kosoo.photoorganizer;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {

    private static final int REQ_PHOTOS = 1001;

    private AppSettings settings;
    private GeoNamer geoNamer;

    private TextView tvPermStatus;
    private TextView tvAllFilesHint;
    private TextView tvStatus;
    private TextView tvCustomSummary;
    private ProgressBar progress;
    private Button btnScan;
    private Button btnUndo;

    private CheckBox cbCam, cbShot, cbPictures, cbDownload, cbAll;
    private RadioButton rbMove, rbCopy;
    private Switch swRegionTop, swUnknownRegion;

    private volatile boolean scanning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        settings = new AppSettings(this);
        geoNamer = new GeoNamer(this);
        Session.settings = settings;

        tvPermStatus = findViewById(R.id.tvPermStatus);
        tvAllFilesHint = findViewById(R.id.tvAllFilesHint);
        tvStatus = findViewById(R.id.tvStatus);
        tvCustomSummary = findViewById(R.id.tvCustomSummary);
        progress = findViewById(R.id.progress);
        btnScan = findViewById(R.id.btnScan);
        btnUndo = findViewById(R.id.btnUndo);

        cbCam = findViewById(R.id.cbCam);
        cbShot = findViewById(R.id.cbScreenshot);
        cbPictures = findViewById(R.id.cbPictures);
        cbDownload = findViewById(R.id.cbDownload);
        cbAll = findViewById(R.id.cbAll);
        rbMove = findViewById(R.id.rbMove);
        rbCopy = findViewById(R.id.rbCopy);
        swRegionTop = findViewById(R.id.swRegionTop);
        swUnknownRegion = findViewById(R.id.swUnknownRegion);

        cbCam.setChecked(settings.scanCam());
        cbShot.setChecked(settings.scanShot());
        cbPictures.setChecked(settings.scanPictures());
        cbDownload.setChecked(settings.scanDownload());
        cbAll.setChecked(settings.scanAll());
        rbMove.setChecked(settings.moveMode());
        rbCopy.setChecked(!settings.moveMode());
        swRegionTop.setChecked(settings.regionTop());
        swUnknownRegion.setChecked(settings.unknownFolder());

        findViewById(R.id.btnPhotoPerm).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requestPhotoPermissions();
            }
        });

        findViewById(R.id.btnAllFilesPerm).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openAllFilesSettings();
            }
        });

        findViewById(R.id.btnCustomFolder).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, CustomFolderActivity.class));
            }
        });

        btnScan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startScan();
            }
        });

        btnUndo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmUndo();
            }
        });

        updatePermissionStatus();
        updateCustomSummary();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updatePermissionStatus();
        updateCustomSummary();
        updateUndoButton();
    }

    private void updateCustomSummary() {
        List<CustomFolder> list = settings.customFolders();
        if (list.isEmpty()) {
            tvCustomSummary.setText("등록된 커스텀 폴더가 없습니다. 기본 6개 폴더(인물·풍경·음식·동물·문서_캡처·기타)로 분류합니다.");
        } else {
            StringBuilder sb = new StringBuilder("등록: ");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(list.get(i).name);
                if (!list.get(i).keywords.isEmpty()) {
                    sb.append("(").append(String.join(", ", list.get(i).keywords)).append(")");
                }
            }
            tvCustomSummary.setText(sb.toString());
        }
    }

    private void updateUndoButton() {
        int count = MoveEngine.undoableCount(this);
        if (count > 0) {
            btnUndo.setEnabled(true);
            btnUndo.setText("최근 정리 되돌리기 (" + count + "장)");
        } else {
            btnUndo.setEnabled(false);
            btnUndo.setText("최근 정리 되돌리기 (내역 없음)");
        }
    }

    // ---------- 권한 ----------

    private boolean hasPhotoPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            return checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED;
        }
        return checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    private boolean hasAllFiles() {
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                return Environment.isExternalStorageManager();
            } catch (Exception e) {
                return false;
            }
        }
        return checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    private void updatePermissionStatus() {
        boolean photo = hasPhotoPermission();
        boolean all = hasAllFiles();
        String text = (photo ? "사진 접근 권한: 허용됨" : "사진 접근 권한: 필요")
                + "   ·   "
                + (all ? "모든 파일 접근: 허용됨" : "모든 파일 접근: 필요");
        tvPermStatus.setText(text);
        tvAllFilesHint.setText(all
                ? "폴더 간 실제 파일 이동이 가능한 상태입니다."
                : getString(R.string.perm_all_files_hint));
    }

    private void requestPhotoPermissions() {
        List<String> perms = new ArrayList<>();
        if (Build.VERSION.SDK_INT >= 33) {
            perms.add(Manifest.permission.READ_MEDIA_IMAGES);
        } else {
            perms.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }
        if (Build.VERSION.SDK_INT >= 29) {
            perms.add(Manifest.permission.ACCESS_MEDIA_LOCATION);
        }
        requestPermissions(perms.toArray(new String[0]), REQ_PHOTOS);
    }

    private void openAllFilesSettings() {
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                Intent i = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(i);
                Toast.makeText(this, "목록에서 '사진 자동 정리'를 찾아 '허용'을 눌러 주세요.", Toast.LENGTH_LONG).show();
                return;
            } catch (Exception ignored) {
            }
            try {
                startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
                return;
            } catch (Exception ignored) {
            }
        }
        requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQ_PHOTOS);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        updatePermissionStatus();
        if (requestCode == REQ_PHOTOS && !hasPhotoPermission()) {
            Toast.makeText(this, "사진 접근 권한이 없으면 사진을 읽을 수 없습니다.", Toast.LENGTH_LONG).show();
        }
    }

    // ---------- 스캔 ----------

    private void startScan() {
        if (scanning) return;
        if (!hasPhotoPermission() && !hasAllFiles()) {
            requestPhotoPermissions();
            Toast.makeText(this, "먼저 사진 접근 권한을 허용해 주세요.", Toast.LENGTH_LONG).show();
            return;
        }

        final Set<String> roots = new LinkedHashSet<>();
        if (cbCam.isChecked()) roots.add("DCIM/Camera");
        if (cbShot.isChecked()) roots.add("DCIM/Screenshots");
        if (cbPictures.isChecked()) roots.add("Pictures");
        if (cbDownload.isChecked()) roots.add("Download");
        final boolean scanAll = cbAll.isChecked();

        settings.setScanFlags(cbCam.isChecked(), cbShot.isChecked(), cbPictures.isChecked(),
                cbDownload.isChecked(), cbAll.isChecked());
        boolean moveMode = rbMove.isChecked();
        settings.setMoveMode(moveMode);
        settings.setRegionTop(swRegionTop.isChecked());
        settings.setUnknownFolder(swUnknownRegion.isChecked());

        if (!scanAll && roots.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("스캔할 폴더를 선택해 주세요")
                    .setMessage("스캔 대상 폴더를 하나 이상 선택하거나 '폰 전체 사진'을 켜 주세요.")
                    .setPositiveButton("확인", null)
                    .show();
            return;
        }

        scanning = true;
        btnScan.setEnabled(false);
        progress.setVisibility(View.VISIBLE);
        progress.setProgress(0);
        tvStatus.setText("사진 목록을 읽는 중…");

        final List<CustomFolder> custom = settings.customFolders();

        new Thread(new Runnable() {
            @Override
            public void run() {
                final List<PhotoItem> items = Scanner.scan(MainActivity.this, roots, scanAll,
                        new Scanner.Listener() {
                            @Override
                            public void onScanning(final int found) {
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        tvStatus.setText("사진 목록 읽는 중… " + found + "장");
                                    }
                                });
                            }
                        });

                if (items.isEmpty()) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            finishScanUi();
                            tvStatus.setText("사진을 찾지 못했습니다.");
                            new AlertDialog.Builder(MainActivity.this)
                                    .setTitle("사진을 찾지 못했습니다")
                                    .setMessage("선택한 폴더에 사진이 없거나 권한이 부족합니다.\n"
                                            + "스캔 폴더를 바꾸거나 '폰 전체 사진'을 켜 보세요.")
                                    .setPositiveButton("확인", null)
                                    .show();
                        }
                    });
                    return;
                }

                // 1) EXIF GPS → 지역명
                final int total = items.size();
                int geoDone = 0;
                for (PhotoItem it : items) {
                    geoDone++;
                    geoNamer.attachGps(it);
                    if (it.hasGps) {
                        it.region = geoNamer.lookup(it.lat, it.lon);
                        it.regionResolved = true;
                    }
                    if (geoDone % 10 == 0) {
                        final int d = geoDone;
                        final String now = it.regionOrUnknown();
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                progress.setProgress(10 + (int) (20.0 * d / Math.max(1, total)));
                                tvStatus.setText("촬영 위치 확인 중… " + d + "/" + total + " · " + now);
                            }
                        });
                    }
                }

                final Set<String> regions = new HashSet<>();
                for (PhotoItem it : items) {
                    if (it.region != null && !it.region.trim().isEmpty()) regions.add(it.region);
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        tvStatus.setText("AI로 사진을 분류하는 중… 0/" + total);
                        Classifier classifier = new Classifier(MainActivity.this, custom);
                        classifyAt(classifier, items, 0, regions);
                    }
                });
            }
        }).start();
    }

    private void classifyAt(final Classifier classifier, final List<PhotoItem> items,
                            final int index, final Set<String> regions) {
        if (index >= items.size()) {
            classifier.close();
            finishScan(items, regions);
            return;
        }
        final PhotoItem item = items.get(index);
        progress.setProgress(30 + (int) (68.0 * index / Math.max(1, items.size())));
        tvStatus.setText("AI로 사진을 분류하는 중… " + (index + 1) + "/" + items.size()
                + " · " + item.displayRegion() + " / " + item.category);
        classifier.classify(item, new Classifier.Callback() {
            @Override
            public void onDone(PhotoItem done) {
                classifyAt(classifier, items, index + 1, regions);
            }
        });
    }

    private void finishScan(List<PhotoItem> items, Set<String> regions) {
        Session.items = items;
        Session.regionTop = settings.regionTop();
        Session.unknownFolder = settings.unknownFolder();
        Session.moveMode = settings.moveMode();
        Session.distinctRegions = regions.size();

        finishScanUi();
        progress.setProgress(100);
        tvStatus.setText(String.format(Locale.KOREA,
                "분류 완료 · 사진 %d장 · 지역 %d곳", items.size(), regions.size()));

        Intent i = new Intent(this, PreviewActivity.class);
        startActivity(i);
    }

    private void finishScanUi() {
        scanning = false;
        btnScan.setEnabled(true);
        progress.setVisibility(View.GONE);
    }

    private void confirmUndo() {
        final int count = MoveEngine.undoableCount(this);
        if (count <= 0) {
            Toast.makeText(this, "되돌릴 작업 내역이 없습니다.", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("최근 정리 되돌리기")
                .setMessage("마지막으로 이동한 사진 " + count + "장을 원래 폴더로 되돌립니다.\n계속할까요?")
                .setNegativeButton("취소", null)
                .setPositiveButton("되돌리기", (dialog, which) -> {
                    final ProgressDialog pd = new ProgressDialog(this);
                    pd.setMessage("되돌리는 중…");
                    pd.setCancelable(false);
                    pd.show();
                    new Thread(() -> {
                        final MoveEngine.Result r = MoveEngine.undoLast(MainActivity.this);
                        runOnUiThread(() -> {
                            pd.dismiss();
                            updateUndoButton();
                            new AlertDialog.Builder(MainActivity.this)
                                    .setTitle("되돌리기 결과")
                                    .setMessage(r.message)
                                    .setPositiveButton("확인", null)
                                    .show();
                        });
                    }).start();
                })
                .show();
    }
}
