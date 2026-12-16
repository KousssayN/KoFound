package com.lostfound.platform;

import com.lostfound.platform.entity.Report;
import com.lostfound.platform.entity.ReportStatus;
import com.lostfound.platform.repository.ReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class ExpiryService {

    @Autowired
    private ReportRepository reportRepository;

    // Runs every day at 1:00 AM
    @Scheduled(cron = "0 0 1 * * ?")
    @Transactional
    public void expireOldReports() {
        System.out.println("Running auto-expiry job...");
        LocalDate today = LocalDate.now();
        // Find reports where expires_at < today and status is not already RECOVERED or EXPIRED
        List<Report> expiredReports = reportRepository.findByExpiresAtBeforeAndStatusNot(today, ReportStatus.RECOVERED);
        
        for (Report report : expiredReports) {
            if (report.getStatus() != ReportStatus.EXPIRED && report.getStatus() != ReportStatus.RECOVERED) {
                report.setStatus(ReportStatus.EXPIRED);
                reportRepository.save(report);
                System.out.println("Report " + report.getId() + " marked as EXPIRED (expiry date: " + report.getExpiresAt() + ")");
            }
        }
        System.out.println("Expiry job completed. " + expiredReports.size() + " reports expired.");
    }
}