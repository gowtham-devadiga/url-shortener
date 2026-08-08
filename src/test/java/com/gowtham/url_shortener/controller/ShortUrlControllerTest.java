package com.gowtham.url_shortener.controller;

import com.gowtham.url_shortener.dto.ShortenUrlResponse;
import com.gowtham.url_shortener.dto.UrlAnalyticsResponse;
import com.gowtham.url_shortener.exception.GlobalExceptionHandler;
import com.gowtham.url_shortener.exception.ShortCodeAlreadyExistsException;
import com.gowtham.url_shortener.exception.ShortUrlNotFoundException;
import com.gowtham.url_shortener.service.ShortUrlService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ShortUrlControllerTest {

    @Mock
    private ShortUrlService shortUrlService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        ShortUrlController shortUrlController =
                new ShortUrlController(shortUrlService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(shortUrlController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("POST /api/urls should create a short URL")
    void shortenUrl_shouldReturnCreatedShortUrl() throws Exception {

        LocalDateTime createdAt =
                LocalDateTime.of(2026, 7, 27, 10, 30);

        ShortenUrlResponse response =
                new ShortenUrlResponse(
                        1L,
                        "https://www.google.com",
                        "abc123",
                        "http://localhost:8080/abc123",
                        createdAt
                );

        when(shortUrlService.createShortUrl(any()))
                .thenReturn(response);

        String requestBody = """
                {
                  "originalUrl": "https://www.google.com",
                  "customAlias": "abc123"
                }
                """;

        mockMvc.perform(
                        post("/api/urls")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.originalUrl")
                        .value("https://www.google.com"))
                .andExpect(jsonPath("$.shortCode")
                        .value("abc123"))
                .andExpect(jsonPath("$.shortUrl")
                        .value("http://localhost:8080/abc123"))
                .andExpect(jsonPath("$.createdAt")
                        .value("2026-07-27T10:30:00"));

        verify(shortUrlService).createShortUrl(any());
    }

    @Test
    @DisplayName("POST /api/urls should return 400 when original URL is blank")
    void shortenUrl_shouldReturnBadRequestForBlankOriginalUrl()
            throws Exception {

        String requestBody = """
                {
                  "originalUrl": "",
                  "customAlias": "abc123"
                }
                """;

        mockMvc.perform(
                        post("/api/urls")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error")
                        .value("Validation Failed"))
                .andExpect(jsonPath("$.messages.originalUrl")
                        .value("Original URL is required"));

        verify(shortUrlService, never())
                .createShortUrl(any());
    }

    @Test
    @DisplayName("POST /api/urls should return 400 when original URL is missing")
    void shortenUrl_shouldReturnBadRequestWhenOriginalUrlIsMissing()
            throws Exception {

        String requestBody = """
                {
                  "customAlias": "abc123"
                }
                """;

        mockMvc.perform(
                        post("/api/urls")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error")
                        .value("Validation Failed"))
                .andExpect(jsonPath("$.messages.originalUrl")
                        .value("Original URL is required"));

        verify(shortUrlService, never())
                .createShortUrl(any());
    }

    @Test
    @DisplayName("POST /api/urls should return 400 for expiration in the past")
    void shortenUrl_shouldReturnBadRequestForPastExpiration()
            throws Exception {

        String requestBody = """
                {
                  "originalUrl": "https://www.google.com",
                  "expiresAt": "2020-01-01T10:00:00"
                }
                """;

        mockMvc.perform(
                        post("/api/urls")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error")
                        .value("Validation Failed"))
                .andExpect(jsonPath("$.messages.expiresAt")
                        .value("Expiration time must be in the future"));

        verify(shortUrlService, never())
                .createShortUrl(any());
    }

    @Test
    @DisplayName("POST /api/urls should return 409 for duplicate alias")
    void shortenUrl_shouldReturnConflictForDuplicateAlias()
            throws Exception {

        when(shortUrlService.createShortUrl(any()))
                .thenThrow(
                        new ShortCodeAlreadyExistsException(
                                "The custom alias 'abc123' already exists."
                        )
                );

        String requestBody = """
                {
                  "originalUrl": "https://www.google.com",
                  "customAlias": "abc123"
                }
                """;

        mockMvc.perform(
                        post("/api/urls")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error")
                        .value("Conflict"))
                .andExpect(jsonPath("$.message")
                        .value(
                                "The custom alias 'abc123' already exists."
                        ));

        verify(shortUrlService).createShortUrl(any());
    }

    @Test
    @DisplayName("GET /api/urls/{shortCode} should return analytics")
    void getAnalytics_shouldReturnAnalytics() throws Exception {

        LocalDateTime createdAt =
                LocalDateTime.of(2026, 7, 20, 10, 30);

        LocalDateTime expiresAt =
                LocalDateTime.of(2026, 8, 20, 10, 30);

        UrlAnalyticsResponse response =
                new UrlAnalyticsResponse(
                        "https://www.youtube.com",
                        "yt1234",
                        "http://localhost:8080/yt1234",
                        25L,
                        createdAt,
                        expiresAt
                );

        when(shortUrlService.getAnalytics("yt1234"))
                .thenReturn(response);

        mockMvc.perform(
                        get("/api/urls/yt1234")
                )
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.originalUrl")
                        .value("https://www.youtube.com"))
                .andExpect(jsonPath("$.shortCode")
                        .value("yt1234"))
                .andExpect(jsonPath("$.shortUrl")
                        .value("http://localhost:8080/yt1234"))
                .andExpect(jsonPath("$.clickCount")
                        .value(25))
                .andExpect(jsonPath("$.createdAt")
                        .value("2026-07-20T10:30:00"))
                .andExpect(jsonPath("$.expiresAt")
                        .value("2026-08-20T10:30:00"));

        verify(shortUrlService).getAnalytics("yt1234");
    }

    @Test
    @DisplayName("GET /api/urls/{shortCode} should return 404 when missing")
    void getAnalytics_shouldReturnNotFoundForUnknownCode()
            throws Exception {

        when(shortUrlService.getAnalytics("missing"))
                .thenThrow(
                        new ShortUrlNotFoundException(
                                "Short URL not found for code: missing"
                        )
                );

        mockMvc.perform(
                        get("/api/urls/missing")
                )
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error")
                        .value("Not Found"))
                .andExpect(jsonPath("$.message")
                        .value(
                                "Short URL not found for code: missing"
                        ));

        verify(shortUrlService).getAnalytics("missing");
    }

    @Test
    @DisplayName("POST /api/urls should return 500 for unexpected errors")
    void shortenUrl_shouldReturnInternalServerError()
            throws Exception {

        when(shortUrlService.createShortUrl(any()))
                .thenThrow(
                        new RuntimeException("Database unavailable")
                );

        String requestBody = """
                {
                  "originalUrl": "https://www.google.com"
                }
                """;

        mockMvc.perform(
                        post("/api/urls")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error")
                        .value("Internal Server Error"))
                .andExpect(jsonPath("$.message")
                        .value("An unexpected error occurred"));

        verify(shortUrlService).createShortUrl(any());
    }
}