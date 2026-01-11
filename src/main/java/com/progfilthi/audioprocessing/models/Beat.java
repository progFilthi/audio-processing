package com.progfilthi.audioprocessing.models;

import com.progfilthi.audioprocessing.enums.BeatStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.proxy.HibernateProxy;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "beats")
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Beat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String originalFileName;

    @Column(nullable = false)
    private String filePath;

    private Long fileSize;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BeatStatus beatStatus = BeatStatus.PENDING;

    // NEW: Processing metadata fields
    private Integer bpm;
    private Double durationSeconds;
    private String bitrate;
    private String format;

    // NEW: Processed file paths
    private String taggedFilePath;
    private String hqFilePath;

    // NEW: Error tracking
    private String errorMessage;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // NEW: Processing timestamps
    private LocalDateTime processingStartedAt;
    private LocalDateTime processingCompletedAt;

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        Class<?> oEffectiveClass = o instanceof HibernateProxy ? ((HibernateProxy) o).getHibernateLazyInitializer().getPersistentClass() : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass() : this.getClass();
        if (thisEffectiveClass != oEffectiveClass) return false;
        Beat beat = (Beat) o;
        return getId() != null && Objects.equals(getId(), beat.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode() : getClass().hashCode();
    }
}