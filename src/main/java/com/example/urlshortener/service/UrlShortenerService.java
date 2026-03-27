package com.example.urlshortener.service;

import com.example.urlshortener.api.dto.CreateLinkRequest;
import com.example.urlshortener.domain.UrlMapping;
import com.example.urlshortener.repository.UrlMappingRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.GONE;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class UrlShortenerService {

    private static final String BASE62 = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int GENERATED_CODE_LENGTH = 7;
    private static final int MAX_GENERATION_ATTEMPTS = 8;

    private final UrlMappingRepository urlMappingRepository;
    private final String baseUrl;

    public UrlShortenerService(
            UrlMappingRepository urlMappingRepository,
            @Value("${app.base-url:http://localhost:8080}") String baseUrl
    ) {
        this.urlMappingRepository = urlMappingRepository;
        this.baseUrl = baseUrl;
    }

    @Transactional
    public UrlMapping createShortLink(CreateLinkRequest request) {
        validateLongUrl(request.getLongUrl());
        validateExpiry(request.getExpiresAt());

        String shortCode = (request.getCustomCode() == null || request.getCustomCode().isBlank())
                ? generateUniqueCode()
                : request.getCustomCode();

        if (urlMappingRepository.existsByShortCode(shortCode)) {
            throw new ResponseStatusException(CONFLICT, "Short code already exists.");
        }

        UrlMapping mapping = new UrlMapping();
        mapping.setShortCode(shortCode);
        mapping.setLongUrl(request.getLongUrl());
        mapping.setExpiresAt(request.getExpiresAt());
        mapping.setClickCount(0L);
        mapping.setActive(true);

        return urlMappingRepository.save(mapping);
    }

    @Transactional
    public String resolveLongUrl(String shortCode) {
        UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Short URL not found."));

        if (!mapping.isActive()) {
            throw new ResponseStatusException(NOT_FOUND, "Short URL is inactive.");
        }

        if (mapping.getExpiresAt() != null && mapping.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(GONE, "Short URL has expired.");
        }

        mapping.setClickCount(mapping.getClickCount() + 1);
        urlMappingRepository.save(mapping);
        return mapping.getLongUrl();
    }

    public String buildShortUrl(String shortCode) {
        return baseUrl + "/" + shortCode;
    }

    private static void validateLongUrl(String longUrl) {
        try {
            URI uri = URI.create(longUrl);
            String scheme = uri.getScheme();
            if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
                throw new ResponseStatusException(BAD_REQUEST, "URL must start with http:// or https://");
            }
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(BAD_REQUEST, "Invalid URL format.");
        }
    }

    private static void validateExpiry(LocalDateTime expiresAt) {
        if (expiresAt != null && expiresAt.isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(BAD_REQUEST, "Expiry must be in the future.");
        }
    }

    private String generateUniqueCode() {
        for (int i = 0; i < MAX_GENERATION_ATTEMPTS; i++) {
            String candidate = randomBase62(GENERATED_CODE_LENGTH);
            if (!urlMappingRepository.existsByShortCode(candidate)) {
                return candidate;
            }
        }
        throw new ResponseStatusException(CONFLICT, "Unable to generate unique short code. Retry request.");
    }

    private static String randomBase62(int length) {
        StringBuilder builder = new StringBuilder(length);
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < length; i++) {
            builder.append(BASE62.charAt(random.nextInt(BASE62.length())));
        }
        return builder.toString();
    }
}
