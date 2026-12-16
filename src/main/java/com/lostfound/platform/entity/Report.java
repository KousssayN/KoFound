package com.lostfound.platform.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Entity
@Table(name = "reports")
@Data
@NoArgsConstructor

public class Report {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id ;
    @ManyToOne 
    @JoinColumn(name="user_id",nullable=false)
    private User user; // The user who created the report (lost or found)

    @Enumerated(EnumType.STRING)
    private ReportType type; // Lost or Found

    private String title;
    @ManyToOne
@JoinColumn(name = "category_id")
private Category category;
    private String description;
    private String location ;
    private LocalDate date; // Date when the item was lost or found

    private String photoPath ;
    @Enumerated(EnumType.STRING)
    private ReportStatus status=ReportStatus.PENDING; // PENDING, ACTIVE, MATCHED, RECOVERED, EXPIRED

    private LocalDate expiresAt ; // Date when the report expires (e.g., 30 days after creation)

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now(); // Timestamp when the report was created

    private String storageLocation ; 

    @Column(columnDefinition = "tsvector", insertable = false, updatable = false)
private String searchVector;
    

}
