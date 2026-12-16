package com.lostfound.platform;

import com.lostfound.platform.entity.*;
import com.lostfound.platform.repository.MatchRepository;
import com.lostfound.platform.repository.ReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class MatchingService {

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private MatchRepository matchRepository;
    @Autowired
    private EmailService emailService;

    /**
     * Finds matches for a newly created report.
     * Compares it with all active reports of the opposite type.
     */
    public void findMatchesForReport(Report newReport) {
        // Skip if report is already recovered or expired
        if (newReport.getStatus() == ReportStatus.RECOVERED || newReport.getStatus() == ReportStatus.EXPIRED) {
            return;
        }
        System.out.println("=== findMatchesForReport called for report ID: " + newReport.getId());

        String oppositeType = newReport.getType() == ReportType.LOST ? "FOUND" : "LOST";
        String query = (newReport.getTitle() + " " + newReport.getDescription()).toLowerCase();
        System.out.println("Query text: " + query);
        List<Object[]> textMatches = reportRepository.findSimilarByText(
                newReport.getId(),
                newReport.getUser().getId(),
                query,
                oppositeType);
        System.out.println("Number of text matches: " + textMatches.size());
        for (Object[] match : textMatches) {
            Long similarId = (Long) match[0];
            Float textRank = (Float) match[1];
            Report opposite = reportRepository.findById(similarId).orElse(null);
            if (opposite == null)
                continue;

            double finalScore = calculateFinalScore(newReport, opposite, textRank);
            if (finalScore >= 0.5) {
                // Avoid duplicate matches
                if (matchRepository.findByLostReportAndFoundReport(newReport, opposite) != null ||
                        matchRepository.findByLostReportAndFoundReport(opposite, newReport) != null) {
                    continue;
                }

                Match m = new Match();
                if (newReport.getType() == ReportType.LOST) {
                    m.setLostReport(newReport);
                    m.setFoundReport(opposite);
                } else {
                    m.setLostReport(opposite);
                    m.setFoundReport(newReport);
                }
                m.setScore(finalScore);
                m.setStatus(MatchStatus.PENDING);
                m.setCreatedAt(LocalDateTime.now());
                matchRepository.save(m);
                System.out.println("Match saved: " + m.getId() + " score=" + finalScore);
                // After matchRepository.save(m);
                if (finalScore >= 0.7) {
                    emailService.sendMatchNotification(m);
                    System.out.println("Email notification sent for match ID: " + m.getId());
                }

            }

        }

    }

    /**
     * Calculates final similarity score between two reports.
     * Uses PostgreSQL full‑text rank for text (30%), category (40%),
     * location word overlap (20%), and date proximity (10%).
     */
    private double calculateFinalScore(Report a, Report b, double textRank) {
        double score = 0.0;

        // 1. Category match (40%) – must match exactly
        if (a.getCategory() != null && b.getCategory() != null &&
                a.getCategory().getId().equals(b.getCategory().getId())) {
            score += 0.4;
        } else {
            return 0; // different category = no match
        }

        // 2. Text similarity (30%) – from PostgreSQL full‑text rank
        score += textRank * 0.3;

        // 3. Location similarity (20%) – word overlap
        double locationScore = calculateLocationOverlap(a.getLocation(), b.getLocation());
        score += locationScore * 0.2;

        // 4. Date proximity (10%)
        long daysDiff = Math.abs(ChronoUnit.DAYS.between(a.getDate(), b.getDate()));
        double dateScore = Math.max(0, 1.0 - (daysDiff / 30.0));
        score += dateScore * 0.1;

        return score;
    }

    /**
     * Calculates word overlap between two location strings.
     */
    private double calculateLocationOverlap(String locA, String locB) {
        if (locA == null || locB == null)
            return 0;
        String[] wordsA = locA.toLowerCase().split("\\W+");
        String[] wordsB = locB.toLowerCase().split("\\W+");
        int common = 0;
        for (String wa : wordsA) {
            if (wa.length() < 3)
                continue;
            for (String wb : wordsB) {
                if (wa.equals(wb)) {
                    common++;
                    break;
                }
            }
        }
        int total = Math.min(wordsA.length, wordsB.length);
        return total == 0 ? 0 : (double) common / total;
    }
}