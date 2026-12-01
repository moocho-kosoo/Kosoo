package com.kosoo.photoorganizer;

import android.content.Context;
import android.media.MediaScannerConnection;
import android.os.Environment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** 실제 파일 이동/복사 실행과 되돌리기. */
public final class MoveEngine {

    private static final String LOG_FILE = "move_log.json";
    private static final int MAX_BATCHES = 10;

    public static class Result {
        public boolean move = true;
        public int ok = 0;
        public int failed = 0;
        public final Map<String, Integer> folders = new LinkedHashMap<>();
        public final List<String> errors = new ArrayList<>();
        public String message = "";
    }

    public interface Progress {
        void onProgress(int done, int total, String target);
    }

    public static File baseDir() {
        return new File(Environment.getExternalStorageDirectory(), Constants.ROOT_REL);
    }

    public static Result run(Context ctx, List<PhotoItem> items, OrgPlan plan,
                             boolean moveMode, Progress progress) {
        Result result = new Result();
        result.move = moveMode;
        File base = baseDir();
        if (!base.exists() && !base.mkdirs()) {
            result.message = "정리 폴더를 만들 수 없습니다: " + base.getAbsolutePath()
                    + "\n모든 파일 접근 권한을 허용했는지 확인해 주세요.";
            return result;
        }

        List<PhotoItem> targets = new ArrayList<>();
        for (PhotoItem it : items) {
            if (it != null && !it.moved) targets.add(it);
        }

        List<String[]> logItems = new ArrayList<>();
        int total = targets.size();
        int done = 0;

        for (PhotoItem item : targets) {
            done++;
            if (item.path == null || item.path.isEmpty()) {
                result.failed++;
                addError(result, item, "파일 경로를 알 수 없음");
                if (progress != null) progress.onProgress(done, total, "");
                continue;
            }
            File src = new File(item.path);
            if (!src.exists() || !src.canRead()) {
                result.failed++;
                addError(result, item, "원본을 읽을 수 없음(권한 또는 이미 이동됨)");
                if (progress != null) progress.onProgress(done, total, "");
                continue;
            }

            String dirRel = plan.dirFor(item);
            File destDir = new File(base, dirRel);
            if (!destDir.exists() && !destDir.mkdirs()) {
                result.failed++;
                addError(result, item, "폴더 생성 실패: " + dirRel);
                if (progress != null) progress.onProgress(done, total, dirRel);
                continue;
            }

            File dest = uniqueFile(destDir, src.getName());
            boolean ok;
            if (moveMode) {
                ok = moveFile(src, dest);
                if (ok) item.moved = true;
            } else {
                ok = copyFile(src, dest);
            }

            if (ok) {
                result.ok++;
                Integer c = result.folders.get(dirRel);
                result.folders.put(dirRel, c == null ? 1 : c + 1);
                logItems.add(new String[]{src.getAbsolutePath(), dest.getAbsolutePath(),
                        moveMode ? "move" : "copy"});
                try {
                    MediaScannerConnection.scanFile(ctx,
                            new String[]{dest.getAbsolutePath(), src.getAbsolutePath()},
                            null, null);
                } catch (Exception ignored) {
                }
            } else {
                result.failed++;
                addError(result, item, "이동/복사 실패: " + dirRel);
            }
            if (progress != null) progress.onProgress(done, total, dirRel);
        }

        if (!logItems.isEmpty()) {
            appendLog(ctx, logItems, moveMode);
        }

        result.message = String.format(Locale.KOREA, "%s %d장 완료 · 실패 %d장",
                moveMode ? "이동" : "복사", result.ok, result.failed);
        return result;
    }

    private static void addError(Result r, PhotoItem item, String reason) {
        if (r.errors.size() < 40) {
            r.errors.add((item.name == null ? "사진" : item.name) + " · " + reason);
        }
    }

    /** 같은 이름이 있으면 "이름_1.jpg" 처럼 번호를 붙인다. */
    private static File uniqueFile(File dir, String name) {
        File f = new File(dir, name);
        if (!f.exists()) return f;
        String base = name;
        String ext = "";
        int dot = name.lastIndexOf('.');
        if (dot > 0) {
            base = name.substring(0, dot);
            ext = name.substring(dot);
        }
        int i = 1;
        while (i < 10000) {
            File candidate = new File(dir, base + "_" + i + ext);
            if (!candidate.exists()) return candidate;
            i++;
        }
        return new File(dir, base + "_" + System.currentTimeMillis() + ext);
    }

    private static boolean moveFile(File src, File dest) {
        try {
            if (src.renameTo(dest)) return true;
        } catch (Exception ignored) {
        }
        if (copyFile(src, dest)) {
            try {
                return src.delete();
            } catch (Exception e) {
                return false;
            }
        }
        return false;
    }

    private static boolean copyFile(File src, File dest) {
        InputStream in = null;
        OutputStream out = null;
        try {
            in = new FileInputStream(src);
            out = new FileOutputStream(dest);
            byte[] buf = new byte[64 * 1024];
            int len;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
            out.flush();
            return true;
        } catch (Exception e) {
            try {
                if (dest.exists()) dest.delete();
            } catch (Exception ignored) {
            }
            return false;
        } finally {
            try {
                if (in != null) in.close();
            } catch (Exception ignored) {
            }
            try {
                if (out != null) out.close();
            } catch (Exception ignored) {
            }
        }
    }

    // ---------- 되돌리기 로그 ----------

    private static File logFile(Context ctx) {
        return new File(ctx.getFilesDir(), LOG_FILE);
    }

    private static synchronized JSONArray readBatches(Context ctx) {
        File f = logFile(ctx);
        if (!f.exists()) return new JSONArray();
        try {
            String text = readText(f);
            return new JSONArray(text);
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    private static String readText(File f) throws Exception {
        InputStream in = new FileInputStream(f);
        try {
            byte[] buf = new byte[(int) f.length()];
            int read = in.read(buf);
            return new String(buf, 0, Math.max(read, 0), "UTF-8");
        } finally {
            in.close();
        }
    }

    private static synchronized void writeBatches(Context ctx, JSONArray arr) {
        File f = logFile(ctx);
        try {
            OutputStream out = new FileOutputStream(f);
            try {
                out.write(arr.toString().getBytes("UTF-8"));
            } finally {
                out.close();
            }
        } catch (Exception ignored) {
        }
    }

    private static void appendLog(Context ctx, List<String[]> entries, boolean moveMode) {
        try {
            JSONArray batches = readBatches(ctx);
            JSONObject batch = new JSONObject();
            batch.put("time", System.currentTimeMillis());
            batch.put("move", moveMode);
            JSONArray items = new JSONArray();
            for (String[] e : entries) {
                JSONObject o = new JSONObject();
                o.put("from", e[0]);
                o.put("to", e[1]);
                o.put("op", e[2]);
                items.put(o);
            }
            batch.put("items", items);

            JSONArray next = new JSONArray();
            next.put(batch);
            for (int i = 0; i < batches.length() && i < MAX_BATCHES - 1; i++) {
                next.put(batches.get(i));
            }
            writeBatches(ctx, next);
        } catch (Exception ignored) {
        }
    }

    /** 마지막 정리 작업에서 옮긴 파일 수(복사 모드에서는 되돌릴 대상이 없음). */
    public static int undoableCount(Context ctx) {
        JSONArray batches = readBatches(ctx);
        if (batches.length() == 0) return 0;
        try {
            JSONObject last = batches.getJSONObject(0);
            if (!last.optBoolean("move", true)) return 0;
            return last.optJSONArray("items") == null ? 0 : last.getJSONArray("items").length();
        } catch (Exception e) {
            return 0;
        }
    }

    /** 마지막 이동 작업을 원래 위치로 되돌린다. */
    public static Result undoLast(Context ctx) {
        Result result = new Result();
        JSONArray batches = readBatches(ctx);
        if (batches.length() == 0) {
            result.message = "되돌릴 작업 내역이 없습니다.";
            return result;
        }
        try {
            JSONObject batch = batches.getJSONObject(0);
            if (!batch.optBoolean("move", true)) {
                result.message = "최근 작업은 복사라 되돌릴 파일이 없습니다(원본이 그대로 있음).";
                return result;
            }
            JSONArray items = batch.optJSONArray("items");
            if (items == null || items.length() == 0) {
                result.message = "되돌릴 작업 내역이 없습니다.";
                return result;
            }

            for (int i = items.length() - 1; i >= 0; i--) {
                JSONObject o = items.getJSONObject(i);
                File from = new File(o.getString("from"));
                File to = new File(o.getString("to"));
                if (!to.exists()) {
                    result.failed++;
                    continue;
                }
                File parent = from.getParentFile();
                if (parent != null && !parent.exists()) parent.mkdirs();
                File target = uniqueFile(parent == null ? to.getParentFile() : parent, from.getName());
                if (moveFile(to, target)) {
                    result.ok++;
                    try {
                        MediaScannerConnection.scanFile(ctx,
                                new String[]{target.getAbsolutePath(), to.getAbsolutePath()}, null, null);
                    } catch (Exception ignored) {
                    }
                } else {
                    result.failed++;
                }
            }

            JSONArray remaining = new JSONArray();
            for (int i = 1; i < batches.length(); i++) remaining.put(batches.get(i));
            writeBatches(ctx, remaining);

            cleanEmptyDirs(baseDir());

            result.message = String.format(Locale.KOREA, "되돌리기 완료 · %d장 원래 위치로 복구 (실패 %d장)",
                    result.ok, result.failed);
            return result;
        } catch (Exception e) {
            result.message = "되돌리기 실패: " + e.getMessage();
            return result;
        }
    }

    /** 비어 있는 하위 폴더를 정리한다(사진이 남아 있는 폴더는 그대로 둔다). */
    private static void cleanEmptyDirs(File dir) {
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File child : children) {
            if (child.isDirectory()) {
                cleanEmptyDirs(child);
                File[] inner = child.listFiles();
                if (inner != null && inner.length == 0) {
                    try {
                        child.delete();
                    } catch (Exception ignored) {
                    }
                }
            }
        }
    }

    private MoveEngine() {
    }
}
