package com.example.dashboard.export;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.stereotype.Component;

import com.example.dashboard.dto.ChannelPerformanceReportDto;
import com.example.dashboard.dto.VideoReportDto;

@Component
public class CsvReportExporter {

    public byte[] exportChannelPerformance(
            ChannelPerformanceReportDto report) {
        List<String> headers = List.of(
                "report_title",
                "creator_username",
                "creator_email",
                "period",
                "start_date",
                "end_date",
                "total_videos",
                "total_views",
                "total_likes",
                "total_comments",
                "total_subscribers");

        List<String> values = List.of(
                "Channel Performance Report",
                report.creatorUsername(),
                report.creatorEmail(),
                report.period().getRequestName(),
                report.startDate() == null
                        ? ""
                        : report.startDate().toString(),
                report.endDate() == null
                        ? ""
                        : report.endDate().toString(),
                String.valueOf(report.totalVideos()),
                String.valueOf(report.totalViews()),
                String.valueOf(report.totalLikes()),
                String.valueOf(report.totalComments()),
                String.valueOf(report.totalSubscribers()));

        return createCsv(headers, List.of(values));
    }

    public byte[] exportVideos(
            List<VideoReportDto> videos,
            String period,
            String startDate,
            String endDate) {
        List<String> headers = List.of(
                "report_title",
                "period",
                "start_date",
                "end_date",
                "video_id",
                "title",
                "upload_date",
                "visibility",
                "status",
                "view_count",
                "like_count",
                "comment_count");

        List<List<String>> rows = videos.stream()
                .map(video -> List.of(
                        "Video Report",
                        period,
                        startDate,
                        endDate,
                        video.videoId().toString(),
                        video.title(),
                        video.uploadDate().toString(),
                        video.visibility().name(),
                        video.status().name(),
                        String.valueOf(video.viewCount()),
                        String.valueOf(video.likeCount()),
                        String.valueOf(video.commentCount())))
                .toList();

        return createCsv(headers, rows);
    }

    private byte[] createCsv(
            List<String> headers,
            List<List<String>> rows) {
        StringBuilder csv = new StringBuilder();
        appendRow(csv, headers);

        for (List<String> row : rows) {
            appendRow(csv, row);
        }

        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private void appendRow(
            StringBuilder csv,
            List<String> values) {
        for (int index = 0; index < values.size(); index++) {
            if (index > 0) {
                csv.append(',');
            }

            csv.append(escapeCsv(values.get(index)));
        }

        csv.append("\r\n");
    }

    private String escapeCsv(String value) {
        String normalized = value == null ? "" : value;

        if (normalized.indexOf(',') >= 0
                || normalized.indexOf('"') >= 0
                || normalized.indexOf('\r') >= 0
                || normalized.indexOf('\n') >= 0) {
            return "\"" + normalized.replace("\"", "\"\"") + "\"";
        }

        return normalized;
    }
}
