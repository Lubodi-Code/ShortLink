package com.lubodi.shortlink.dto;

import com.lubodi.shortlink.model.Link;

import java.time.Instant;

/**
 * Response payload describing a short link and its stats.
 */
public record LinkResponse(
        String code,
        String shortUrl,
        String originalUrl,
        long hits,
        Instant createdAt
) {

    /**
     * Builds a response from a {@link Link} entity and a dynamically resolved base URL.
     *
     * @param link    the persisted link
     * @param baseUrl the request-derived base URL (e.g. {@code http://localhost:8080})
     */
    public static LinkResponse from(Link link, String baseUrl) {
        String shortUrl = baseUrl + "/" + link.getCode();
        return new LinkResponse(
                link.getCode(),
                shortUrl,
                link.getOriginalUrl(),
                link.getHits(),
                link.getCreatedAt()
        );
    }
}
