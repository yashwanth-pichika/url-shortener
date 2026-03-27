package com.example.urlshortener.api;

import com.example.urlshortener.api.dto.CreateLinkRequest;
import com.example.urlshortener.api.dto.CreateLinkResponse;
import com.example.urlshortener.domain.UrlMapping;
import com.example.urlshortener.service.UrlShortenerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/links")
public class UrlController {

    private final UrlShortenerService urlShortenerService;

    public UrlController(UrlShortenerService urlShortenerService) {
        this.urlShortenerService = urlShortenerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateLinkResponse createShortLink(@Valid @RequestBody CreateLinkRequest request) {
        UrlMapping mapping = urlShortenerService.createShortLink(request);
        return new CreateLinkResponse(
                mapping.getShortCode(),
                urlShortenerService.buildShortUrl(mapping.getShortCode()),
                mapping.getExpiresAt()
        );
    }
}
