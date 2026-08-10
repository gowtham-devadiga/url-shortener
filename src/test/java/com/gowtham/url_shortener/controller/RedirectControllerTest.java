package com.gowtham.url_shortener.controller;

import com.gowtham.url_shortener.exception.GlobalExceptionHandler;
import com.gowtham.url_shortener.exception.ShortUrlExpiredException;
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

import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class RedirectControllerTest {

    @Mock
    private ShortUrlService shortUrlService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        RedirectController redirectController =
                new RedirectController(
                        shortUrlService,
                        "http://localhost:3000"
                );

        mockMvc = MockMvcBuilders
                .standaloneSetup(redirectController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /{shortCode} should redirect to original URL")
    void redirect_shouldReturnFoundWithLocationHeader()
            throws Exception {

        when(shortUrlService.getOriginalUrl("abc123"))
                .thenReturn("https://www.google.com");

        mockMvc.perform(
                        get("/abc123")
                )
                .andExpect(status().isFound())
                .andExpect(header().string(
                        "Location",
                        "https://www.google.com"
                ))
                .andExpect(content().string(""));

        verify(shortUrlService).getOriginalUrl("abc123");
    }

    @Test
    @DisplayName("GET /{shortCode} should return 404 when code is missing")
    void redirect_shouldReturnNotFoundForUnknownCode()
            throws Exception {

        when(shortUrlService.getOriginalUrl("missing"))
                .thenThrow(
                        new ShortUrlNotFoundException(
                                "Short URL not found for code: missing"
                        )
                );

        mockMvc.perform(
                        get("/missing")
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error")
                        .value("Not Found"))
                .andExpect(jsonPath("$.message")
                        .value(
                                "Short URL not found for code: missing"
                        ));

        verify(shortUrlService).getOriginalUrl("missing");
    }

    @Test
    @DisplayName("GET /{shortCode} should return 410 HTML page when URL is expired")
    void redirect_shouldReturnGoneForExpiredUrl()
            throws Exception {

        when(shortUrlService.getOriginalUrl("expired"))
                .thenThrow(
                        new ShortUrlExpiredException(
                                "This short URL has expired."
                        )
                );

        mockMvc.perform(
                        get("/expired")
                )
                .andExpect(status().isGone())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.TEXT_HTML
                ))
                .andExpect(content().string(
                        org.hamcrest.Matchers.containsString("Link Expired")
                ))
                .andExpect(content().string(
                        org.hamcrest.Matchers.containsString(
                                "This short URL is no longer available"
                        )
                ))
                .andExpect(content().string(
                        org.hamcrest.Matchers.containsString(
                                "Create a New Short URL"
                        )
                ));

        verify(shortUrlService).getOriginalUrl("expired");
    }

    @Test
    @DisplayName("GET /{shortCode} should return 500 for unexpected errors")
    void redirect_shouldReturnInternalServerError()
            throws Exception {

        when(shortUrlService.getOriginalUrl("error"))
                .thenThrow(
                        new RuntimeException("Unexpected failure")
                );

        mockMvc.perform(
                        get("/error")
                )
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error")
                        .value("Internal Server Error"))
                .andExpect(jsonPath("$.message")
                        .value("An unexpected error occurred"));

        verify(shortUrlService).getOriginalUrl("error");
    }
}