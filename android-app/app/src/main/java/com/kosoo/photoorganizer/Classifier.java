package com.kosoo.photoorganizer;

import android.content.Context;
import android.graphics.Bitmap;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions;

import java.util.ArrayList;
import java.util.List;

/**
 * 온디바이스 ML Kit 추론: 얼굴 감지 → 이미지 라벨링 → (한국어) 글자 인식.
 * 사진은 외부로 전송되지 않는다.
 */
public class Classifier {

    public interface Callback {
        void onDone(PhotoItem item);
    }

    private final Context ctx;
    private final List<CustomFolder> custom;
    private final FaceDetector faceDetector;
    private final ImageLabeler labeler;
    private final TextRecognizer textRecognizer;

    public Classifier(Context context, List<CustomFolder> customFolders) {
        this.ctx = context.getApplicationContext();
        this.custom = customFolders;

        FaceDetectorOptions faceOptions = new FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
                .setContourMode(FaceDetectorOptions.CONTOUR_MODE_NONE)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
                .setMinFaceSize(0.1f)
                .build();
        faceDetector = FaceDetection.getClient(faceOptions);

        ImageLabelerOptions labelOptions = new ImageLabelerOptions.Builder()
                .setConfidenceThreshold(0.45f)
                .build();
        labeler = ImageLabeling.getClient(labelOptions);

        textRecognizer = TextRecognition.getClient(new KoreanTextRecognizerOptions.Builder().build());
    }

    public void classify(final PhotoItem item, final Callback callback) {
        final Bitmap bitmap = PhotoIO.decodeSampled(ctx, item, 1024);
        if (bitmap == null) {
            item.category = Constants.CAT_ETC;
            callback.onDone(item);
            return;
        }
        final InputImage image = InputImage.fromBitmap(bitmap, 0);

        faceDetector.process(image).addOnCompleteListener(faceTask -> {
            try {
                if (faceTask.isSuccessful() && faceTask.getResult() != null) {
                    List<Face> faces = faceTask.getResult();
                    item.faces = faces.size();
                }
            } catch (Exception ignored) {
            }

            labeler.process(image).addOnCompleteListener(labelTask -> {
                try {
                    if (labelTask.isSuccessful() && labelTask.getResult() != null) {
                        List<String> labels = new ArrayList<>();
                        for (ImageLabel l : labelTask.getResult()) {
                            String text = l.getText();
                            if (text != null && !text.trim().isEmpty()) labels.add(text.trim());
                        }
                        item.labels = labels;
                    }
                } catch (Exception ignored) {
                }

                textRecognizer.process(image).addOnCompleteListener(textTask -> {
                    try {
                        if (textTask.isSuccessful() && textTask.getResult() != null) {
                            Text result = textTask.getResult();
                            String t = result.getText();
                            item.ocr = t == null ? "" : t;
                        }
                    } catch (Exception ignored) {
                    }
                    try {
                        Scoring.apply(item, custom);
                    } catch (Exception e) {
                        item.category = Constants.CAT_ETC;
                    }
                    if (!bitmap.isRecycled()) bitmap.recycle();
                    callback.onDone(item);
                });
            });
        });
    }

    public void close() {
        try {
            faceDetector.close();
        } catch (Exception ignored) {
        }
        try {
            labeler.close();
        } catch (Exception ignored) {
        }
        try {
            textRecognizer.close();
        } catch (Exception ignored) {
        }
    }
}
