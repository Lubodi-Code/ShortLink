package com.lubodi.shortlink.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "links")
public class Link {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2048)
    private String originalUrl;

    @Column(unique = true, length = 16)
    private String code;

    @Column(nullable = false)
    private long hits = 0L;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Link() {
        // required by JPA
    }

    public Link(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public void prePersistDefaults() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }

    public void incrementHits() {
        this.hits++;
    }

    public Long getId() {
        return id;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public long getHits() {
        return hits;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @jakarta.persistence.PrePersist
    void onCreate() {
        prePersistDefaults();
    }
}
