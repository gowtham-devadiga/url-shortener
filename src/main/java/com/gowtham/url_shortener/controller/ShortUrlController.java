package com.gowtham.url_shortener.controller;

import com.gowtham.url_shortener.dto.ShortenUrlRequest;
import com.gowtham.url_shortener.dto.ShortenUrlResponse;
import com.gowtham.url_shortener.dto.UrlAnalyticsResponse;
import com.gowtham.url_shortener.service.ShortUrlService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(
        name = "URL Shortener",
        description = "Operations for creating short URLs and viewing analytics"
)
@RestController
@RequestMapping("/api/urls")
public class ShortUrlController {

    private final ShortUrlService service;

    public ShortUrlController(ShortUrlService service) {
        this.service = service;
    }

    @Operation(
            summary = "Create a Short URL",
            description = "Creates a short URL with an optional custom alias and expiration time."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Short URL created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request or validation failed"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Custom alias already exists"
            )
    })
    @PostMapping
    public ShortenUrlResponse shortenUrl(
            @Valid @RequestBody ShortenUrlRequest request
    ) {
        return service.createShortUrl(request);
    }

    @Operation(
            summary = "Get URL Analytics",
            description = "Returns the original URL, short code, click count, creation time and expiration details."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Analytics returned successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Short URL not found"
            )
    })
    @GetMapping("/{shortCode}")
    public UrlAnalyticsResponse getAnalytics(
            @PathVariable String shortCode
    ) {
        return service.getAnalytics(shortCode);
    }
}