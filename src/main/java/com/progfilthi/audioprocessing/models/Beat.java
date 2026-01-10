package com.progfilthi.audioprocessing.models;

import com.progfilthi.audioprocessing.enums.BeatStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.proxy.HibernateProxy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "beats")
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor

public class Beat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BeatStatus beatStatus = BeatStatus.PENDING;

    @Column(nullable = false)
    private String originalFileName;

    @Column(nullable = false, length = 500)
    private String originalPath;


    @Column(length = 500)
    private String untaggedPath;

    @Column(length = 500)
    private String taggedPath;

    //beat metadata
    private String description;
    private BigDecimal durationInSeconds;
    private Integer bpm;
    private String format;



    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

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
