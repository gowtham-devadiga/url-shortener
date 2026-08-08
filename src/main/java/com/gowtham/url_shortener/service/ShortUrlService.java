package com.gowtham.url_shortener.service;

import com.gowtham.url_shortener.dto.ShortenUrlRequest;
import com.gowtham.url_shortener.dto.ShortenUrlResponse;
import com.gowtham.url_shortener.dto.UrlAnalyticsResponse;
import com.gowtham.url_shortener.entity.ShortUrl;
import com.gowtham.url_shortener.exception.ShortCodeAlreadyExistsException;
import com.gowtham.url_shortener.exception.ShortUrlExpiredException;
import com.gowtham.url_shortener.exception.ShortUrlNotFoundException;
import com.gowtham.url_shortener.repository.ShortUrlRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class ShortUrlService {

    private static final Logger logger =
            LoggerFactory.getLogger(ShortUrlService.class);

    private static final String CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private static final int SHORT_CODE_LENGTH = 6;

    private final ShortUrlRepository repository;
    private final Random random;

    private final String baseUrl;

    public ShortUrlService(
            ShortUrlRepository repository,
            @Value("${app.base-url}") String baseUrl
    ) {
        this.repository = repository;
        this.random = new Random();

        // Removes a trailing slash, if one was provided.
        this.baseUrl = baseUrl.endsWith("/")
                ? baseUrl.substring(0, baseUrl.length() - 1)
                : baseUrl;
    }

    public ShortenUrlResponse createShortUrl(ShortenUrlRequest request) {

        logger.info(
                "Creating short URL for original URL: {}",
                request.getOriginalUrl()
        );

        String shortCode;

        if (request.getCustomAlias() != null
                && !request.getCustomAlias().isBlank()) {

            shortCode = request.getCustomAlias().trim();

            logger.info(
                    "Custom alias requested: {}",
                    shortCode
            );

            if (repository.existsByShortCode(shortCode)) {

                logger.warn(
                        "Custom alias already exists: {}",
                        shortCode
                );

                throw new ShortCodeAlreadyExistsException(
                        "The custom alias '" + shortCode + "' already exists."
                );
            }

        } else {
            shortCode = generateUniqueShortCode();
        }

        ShortUrl shortUrl = new ShortUrl();

        shortUrl.setOriginalUrl(request.getOriginalUrl());
        shortUrl.setShortCode(shortCode);
        shortUrl.setCreatedAt(LocalDateTime.now());
        shortUrl.setClickCount(0L);
        shortUrl.setExpiresAt(request.getExpiresAt());

        ShortUrl savedUrl = repository.save(shortUrl);

        logger.info(
                "Short URL created successfully. Short code: {}, ID: {}",
                savedUrl.getShortCode(),
                savedUrl.getId()
        );

        return new ShortenUrlResponse(
                savedUrl.getId(),
                savedUrl.getOriginalUrl(),
                savedUrl.getShortCode(),
                buildShortUrl(savedUrl.getShortCode()),
                savedUrl.getCreatedAt()
        );
    }

    private String generateUniqueShortCode() {

        String shortCode;

        do {
            shortCode = generateShortCode();

            if (repository.existsByShortCode(shortCode)) {
                logger.warn(
                        "Generated short code already exists. Retrying: {}",
                        shortCode
                );
            }

        } while (repository.existsByShortCode(shortCode));

        return shortCode;
    }

    private String generateShortCode() {

        StringBuilder shortCode = new StringBuilder();

        for (int i = 0; i < SHORT_CODE_LENGTH; i++) {
            int index = random.nextInt(CHARACTERS.length());
            shortCode.append(CHARACTERS.charAt(index));
        }

        return shortCode.toString();
    }

    public String getOriginalUrl(String shortCode) {

        logger.info(
                "Redirect requested for short code: {}",
                shortCode
        );

        ShortUrl shortUrl = repository.findByShortCode(shortCode)
                .orElseThrow(() -> {

                    logger.warn(
                            "Short URL not found for short code: {}",
                            shortCode
                    );

                    return new ShortUrlNotFoundException(
                            "Short URL not found for code: " + shortCode
                    );
                });

        if (shortUrl.getExpiresAt() != null
                && !shortUrl.getExpiresAt().isAfter(LocalDateTime.now())) {

            logger.warn(
                    "Expired short URL requested. Short code: {}",
                    shortCode
            );

            throw new ShortUrlExpiredException(
                    "This short URL has expired."
            );
        }

        long updatedClickCount = shortUrl.getClickCount() + 1;

        shortUrl.setClickCount(updatedClickCount);

        repository.save(shortUrl);

        logger.info(
                "Redirecting short code {} to {}. Updated click count: {}",
                shortCode,
                shortUrl.getOriginalUrl(),
                updatedClickCount
        );

        return shortUrl.getOriginalUrl();
    }

    public UrlAnalyticsResponse getAnalytics(String shortCode) {

        logger.info(
                "Analytics requested for short code: {}",
                shortCode
        );

        ShortUrl shortUrl = repository.findByShortCode(shortCode)
                .orElseThrow(() -> {

                    logger.warn(
                            "Analytics unavailable. Short URL not found: {}",
                            shortCode
                    );

                    return new ShortUrlNotFoundException(
                            "Short URL not found for code: " + shortCode
                    );
                });

        logger.info(
                "Analytics returned for short code: {}. Click count: {}",
                shortCode,
                shortUrl.getClickCount()
        );

        return new UrlAnalyticsResponse(
                shortUrl.getOriginalUrl(),
                shortUrl.getShortCode(),
                buildShortUrl(shortUrl.getShortCode()),
                shortUrl.getClickCount(),
                shortUrl.getCreatedAt(),
                shortUrl.getExpiresAt()
        );
    }

    private String buildShortUrl(String shortCode) {
        return baseUrl + "/" + shortCode;
    }
}