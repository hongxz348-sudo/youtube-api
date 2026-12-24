package com.example.services;

import java.io.IOException;

import org.springframework.stereotype.Service;

@Service
public class VideoMetadataService {

    public  Long getVideoDuration(String videoPath) throws IOException {

        Process process = new ProcessBuilder(
                "C:/Users/mengk/Downloads/Chrome Download/ffmpeg-9.0.2-essentials_build/ffmpeg-9.0.2-essentials_build/bin/ffprobe.exe",
                "-v", "error",
                "-show_entries", "format=duration",
                "-of", "csv=p=0",
                videoPath).start();

        try {
            String output = new String(
                    process.getInputStream().readAllBytes()).trim();

            if (process.waitFor() != 0 || output.isEmpty()) {
                throw new IOException("Cannot read video duration.");
            }

            return Math.round(Double.parseDouble(output));

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Duration extraction interrupted.", e);
        }
    }
}
