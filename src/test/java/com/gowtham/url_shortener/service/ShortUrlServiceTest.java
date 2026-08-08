package com.gowtham.url_shortener.service;

import com.gowtham.url_shortener.dto.ShortenUrlRequest;
import com.gowtham.url_shortener.dto.ShortenUrlResponse;
import com.gowtham.url_shortener.dto.UrlAnalyticsResponse;
import com.gowtham.url_shortener.entity.ShortUrl;
import com.gowtham.url_shortener.exception.ShortCodeAlreadyExistsException;
import com.gowtham.url_shortener.exception.ShortUrlExpiredException;
import com.gowtham.url_shortener.exception.ShortUrlNotFoundException;
import com.gowtham.url_shortener.repository.ShortUrlRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShortUrlServiceTest {

    private static final String BASE_URL = "http://localhost:8080";

    @Mock
    private ShortUrlRepository repository;

    private ShortUrlService shortUrlService;

    @BeforeEach
    void setUp() {
        shortUrlService = new ShortUrlService(repository, BASE_URL);
    }

    @Test
    @DisplayName("Should create a short URL using a generated short code")
    void createShortUrl_shouldCreateShortUrlWithGeneratedCode() {

        // Arrange
        ShortenUrlRequest request = new ShortenUrlRequest();
        request.setOriginalUrl("https://www.google.com");

        when(repository.existsByShortCode(anyString()))
                .thenReturn(false);

        when(repository.save(any(ShortUrl.class)))
                .thenAnswer(invocation -> {
                    ShortUrl savedUrl = invocation.getArgument(0);

                    ReflectionTestUtils.setField(
                            savedUrl,
                            "id",
                            1L
                    );

                    return savedUrl;
                });

        // Act
        ShortenUrlResponse response =
                shortUrlService.createShortUrl(request);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(
                "https://www.google.com",
                response.getOriginalUrl()
        );

        assertNotNull(response.getShortCode());
        assertEquals(6, response.getShortCode().length());

        assertTrue(
                response.getShortCode()
                        .matches("[A-Za-z0-9]{6}")
        );

        assertEquals(
                BASE_URL + "/" + response.getShortCode(),
                response.getShortUrl()
        );

        assertNotNull(response.getCreatedAt());

        verify(repository).save(any(ShortUrl.class));
    }

    @Test
    @DisplayName("Should create a short URL using a custom alias")
    void createShortUrl_shouldCreateShortUrlWithCustomAlias() {

        // Arrange
        ShortenUrlRequest request = new ShortenUrlRequest();
        request.setOriginalUrl("https://github.com");
        request.setCustomAlias("  github-link  ");

        when(repository.existsByShortCode("github-link"))
                .thenReturn(false);

        when(repository.save(any(ShortUrl.class)))
                .thenAnswer(invocation -> {
                    ShortUrl savedUrl = invocation.getArgument(0);

                    ReflectionTestUtils.setField(
                            savedUrl,
                            "id",
                            2L
                    );

                    return savedUrl;
                });

        // Act
        ShortenUrlResponse response =
                shortUrlService.createShortUrl(request);

        // Assert
        assertNotNull(response);
        assertEquals(2L, response.getId());
        assertEquals("github-link", response.getShortCode());

        assertEquals(
                "http://localhost:8080/github-link",
                response.getShortUrl()
        );

        ArgumentCaptor<ShortUrl> shortUrlCaptor =
                ArgumentCaptor.forClass(ShortUrl.class);

        verify(repository).save(shortUrlCaptor.capture());

        ShortUrl savedUrl = shortUrlCaptor.getValue();

        assertEquals(
                "https://github.com",
                savedUrl.getOriginalUrl()
        );

        assertEquals(
                "github-link",
                savedUrl.getShortCode()
        );

        assertEquals(0L, savedUrl.getClickCount());
        assertNotNull(savedUrl.getCreatedAt());
        assertNull(savedUrl.getExpiresAt());
    }

    @Test
    @DisplayName("Should reject an existing custom alias")
    void createShortUrl_shouldRejectExistingCustomAlias() {

        // Arrange
        ShortenUrlRequest request = new ShortenUrlRequest();
        request.setOriginalUrl("https://github.com");
        request.setCustomAlias("github-link");

        when(repository.existsByShortCode("github-link"))
                .thenReturn(true);

        // Act
        ShortCodeAlreadyExistsException exception =
                assertThrows(
                        ShortCodeAlreadyExistsException.class,
                        () -> shortUrlService.createShortUrl(request)
                );

        // Assert
        assertEquals(
                "The custom alias 'github-link' already exists.",
                exception.getMessage()
        );

        verify(repository).existsByShortCode("github-link");
        verify(repository, never()).save(any(ShortUrl.class));
    }

    @Test
    @DisplayName("Should return original URL and increment click count")
    void getOriginalUrl_shouldReturnUrlAndIncrementClickCount() {

        // Arrange
        ShortUrl shortUrl = createShortUrlEntity(
                1L,
                "https://www.google.com",
                "abc123",
                5L,
                null
        );

        when(repository.findByShortCode("abc123"))
                .thenReturn(Optional.of(shortUrl));

        when(repository.save(any(ShortUrl.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        String originalUrl =
                shortUrlService.getOriginalUrl("abc123");

        // Assert
        assertEquals(
                "https://www.google.com",
                originalUrl
        );

        assertEquals(6L, shortUrl.getClickCount());

        verify(repository).findByShortCode("abc123");
        verify(repository).save(shortUrl);
    }

    @Test
    @DisplayName("Should reject an expired short URL")
    void getOriginalUrl_shouldRejectExpiredUrl() {

        // Arrange
        ShortUrl expiredUrl = createShortUrlEntity(
                1L,
                "https://www.google.com",
                "expired",
                3L,
                LocalDateTime.now().minusMinutes(10)
        );

        when(repository.findByShortCode("expired"))
                .thenReturn(Optional.of(expiredUrl));

        // Act
        ShortUrlExpiredException exception =
                assertThrows(
                        ShortUrlExpiredException.class,
                        () -> shortUrlService.getOriginalUrl("expired")
                );

        // Assert
        assertEquals(
                "This short URL has expired.",
                exception.getMessage()
        );

        assertEquals(3L, expiredUrl.getClickCount());

        verify(repository).findByShortCode("expired");
        verify(repository, never()).save(any(ShortUrl.class));
    }

    @Test
    @DisplayName("Should throw not found when redirect code does not exist")
    void getOriginalUrl_shouldThrowExceptionForUnknownCode() {

        // Arrange
        when(repository.findByShortCode("unknown"))
                .thenReturn(Optional.empty());

        // Act
        ShortUrlNotFoundException exception =
                assertThrows(
                        ShortUrlNotFoundException.class,
                        () -> shortUrlService.getOriginalUrl("unknown")
                );

        // Assert
        assertEquals(
                "Short URL not found for code: unknown",
                exception.getMessage()
        );

        verify(repository).findByShortCode("unknown");
        verify(repository, never()).save(any(ShortUrl.class));
    }

    @Test
    @DisplayName("Should return analytics for an existing short URL")
    void getAnalytics_shouldReturnAnalytics() {

        // Arrange
        LocalDateTime createdAt =
                LocalDateTime.of(2026, 7, 20, 10, 30);

        LocalDateTime expiresAt =
                LocalDateTime.of(2026, 8, 20, 10, 30);

        ShortUrl shortUrl = createShortUrlEntity(
                10L,
                "https://www.youtube.com",
                "yt1234",
                25L,
                expiresAt
        );

        shortUrl.setCreatedAt(createdAt);

        when(repository.findByShortCode("yt1234"))
                .thenReturn(Optional.of(shortUrl));

        // Act
        UrlAnalyticsResponse response =
                shortUrlService.getAnalytics("yt1234");

        // Assert
        assertNotNull(response);

        assertEquals(
                "https://www.youtube.com",
                response.getOriginalUrl()
        );

        assertEquals("yt1234", response.getShortCode());

        assertEquals(
                "http://localhost:8080/yt1234",
                response.getShortUrl()
        );

        assertEquals(25L, response.getClickCount());
        assertEquals(createdAt, response.getCreatedAt());
        assertEquals(expiresAt, response.getExpiresAt());

        verify(repository).findByShortCode("yt1234");
        verify(repository, never()).save(any(ShortUrl.class));
    }

    @Test
    @DisplayName("Should throw not found when analytics code does not exist")
    void getAnalytics_shouldThrowExceptionForUnknownCode() {

        // Arrange
        when(repository.findByShortCode("missing"))
                .thenReturn(Optional.empty());

        // Act
        ShortUrlNotFoundException exception =
                assertThrows(
                        ShortUrlNotFoundException.class,
                        () -> shortUrlService.getAnalytics("missing")
                );

        // Assert
        assertEquals(
                "Short URL not found for code: missing",
                exception.getMessage()
        );

        verify(repository).findByShortCode("missing");
    }

    private ShortUrl createShortUrlEntity(
            Long id,
            String originalUrl,
            String shortCode,
            Long clickCount,
            LocalDateTime expiresAt
    ) {

        ShortUrl shortUrl = new ShortUrl();

        ReflectionTestUtils.setField(shortUrl, "id", id);

        shortUrl.setOriginalUrl(originalUrl);
        shortUrl.setShortCode(shortCode);
        shortUrl.setClickCount(clickCount);
        shortUrl.setCreatedAt(LocalDateTime.now());
        shortUrl.setExpiresAt(expiresAt);

        return shortUrl;
    }
}