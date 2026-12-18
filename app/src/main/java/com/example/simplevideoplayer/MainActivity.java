package com.example.simplevideoplayer;

import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.MediaController;
import android.widget.Toast;
import android.widget.VideoView;
import androidx.appcompat.app.AppCompatActivity;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private VideoView videoView;
    private final List<Integer> videos = new ArrayList<>();
    private int currentIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        videoView = findViewById(R.id.videoView);
        ImageButton btnPrev = findViewById(R.id.btnPrev);
        ImageButton btnPlay = findViewById(R.id.btnPlay);
        ImageButton btnPause = findViewById(R.id.btnPause);
        ImageButton btnNext = findViewById(R.id.btnNext);

        // خواندن خودکار تمام فایل‌های داخل پوشه res/raw
        loadAllRawVideos();

        if (videos.isEmpty()) {
            Toast.makeText(this, "هیچ ویدیویی در پوشه res/raw پیدا نشد!", Toast.LENGTH_LONG).show();
            return;
        }

        MediaController mediaController = new MediaController(this);
        mediaController.setAnchorView(videoView);
        videoView.setMediaController(mediaController);

        // بارگذاری و پخش اولین ویدیو
        loadVideo(currentIndex);

        btnPlay.setOnClickListener(v -> videoView.start());
        btnPause.setOnClickListener(v -> videoView.pause());

        // رفتن به ویدیوی بعدی
        btnNext.setOnClickListener(v -> {
            currentIndex = (currentIndex + 1) % videos.size();
            loadVideo(currentIndex);
        });

        // برگشت به ویدیوی قبلی
        btnPrev.setOnClickListener(v -> {
            currentIndex = (currentIndex - 1 + videos.size()) % videos.size();
            loadVideo(currentIndex);
        });

        // رفتن خودکار به ویدیوی بعدی پس از پایان ویدیوی فعلی
        videoView.setOnCompletionListener(mp -> {
            currentIndex = (currentIndex + 1) % videos.size();
            loadVideo(currentIndex);
        });
    }

    private void loadAllRawVideos() {
        Field[] fields = R.raw.class.getFields();
        for (Field field : fields) {
            try {
                videos.add(field.getInt(null));
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
    }

    private void loadVideo(int index) {
        String videoPath = "android.resource://" + getPackageName() + "/" + videos.get(index);
        videoView.setVideoURI(Uri.parse(videoPath));
        videoView.start();
    }
}