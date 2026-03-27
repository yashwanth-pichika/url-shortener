package com.example.urlshortener.api.dto;

import java.time.LocalDateTime;

public class CreateLinkResponse {

    private final String shortCode;
    private final String shortUrl;
    private final LocalDateTime expiresAt;

    public CreateLinkResponse(String shortCode, String shortUrl, LocalDateTime expiresAt) {
        this.shortCode = shortCode;
        this.shortUrl = shortUrl;
        this.expiresAt = expiresAt;
    }

    public String getShortCode() {
        return shortCode;
    }

    public String getShortUrl() {
        return shortUrl;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
}
