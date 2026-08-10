package com.gowtham.url_shortener.controller;

import com.gowtham.url_shortener.exception.ShortUrlExpiredException;
import com.gowtham.url_shortener.service.ShortUrlService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@Tag(
        name = "Redirect",
        description = "Operations for redirecting short URLs to their original URLs"
)
@RestController
public class RedirectController {

    private final ShortUrlService service;
    private final String frontendUrl;

    public RedirectController(
            ShortUrlService service,
            @Value("${APP_FRONTEND_URL:http://localhost:3000}")
            String frontendUrl
    ) {
        this.service = service;

        this.frontendUrl = frontendUrl.endsWith("/")
                ? frontendUrl.substring(0, frontendUrl.length() - 1)
                : frontendUrl;
    }

    @Operation(
            summary = "Redirect to Original URL",
            description = "Redirects the user to the original URL using the supplied short code."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "302",
                    description = "Redirected successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Short URL not found"
            ),
            @ApiResponse(
                    responseCode = "410",
                    description = "Short URL has expired"
            )
    })
    @GetMapping("/{shortCode}")
    public ResponseEntity<?> redirect(
            @PathVariable String shortCode
    ) {

        try {

            String originalUrl = service.getOriginalUrl(shortCode);

            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(URI.create(originalUrl));

            return new ResponseEntity<>(
                    headers,
                    HttpStatus.FOUND
            );

        } catch (ShortUrlExpiredException exception) {

            String expiredPage = """
                    <!DOCTYPE html>
                    <html lang="en">

                    <head>
                        <meta charset="UTF-8">

                        <meta
                            name="viewport"
                            content="width=device-width, initial-scale=1.0"
                        >

                        <title>Link Expired</title>

                        <style>

                            * {
                                box-sizing: border-box;
                            }

                            body {
                                margin: 0;
                                min-height: 100vh;

                                display: flex;
                                justify-content: center;
                                align-items: center;

                                font-family: Arial, sans-serif;

                                background:
                                    linear-gradient(
                                        135deg,
                                        #090b14,
                                        #13172a
                                    );

                                color: #ffffff;
                            }

                            .container {
                                width: 90%;
                                max-width: 520px;

                                padding: 50px 35px;

                                text-align: center;

                                background: #ffffff;
                                color: #202233;

                                border-radius: 20px;

                                box-shadow:
                                    0 25px 70px
                                    rgba(0, 0, 0, 0.3);
                            }

                            .icon {
                                width: 70px;
                                height: 70px;

                                margin: 0 auto 25px;

                                display: flex;
                                justify-content: center;
                                align-items: center;

                                border-radius: 50%;

                                background: #f0eeff;
                                color: #6557ed;

                                font-size: 32px;
                            }

                            h1 {
                                margin-bottom: 12px;
                                font-size: 32px;
                            }

                            p {
                                margin-bottom: 30px;

                                color: #777b8e;

                                line-height: 1.6;
                            }

                            a {
                                display: inline-block;

                                padding: 13px 24px;

                                border-radius: 10px;

                                background: #6557ed;
                                color: #ffffff;

                                text-decoration: none;
                                font-weight: bold;
                            }

                            a:hover {
                                background: #584bd8;
                            }

                        </style>

                    </head>

                    <body>

                        <div class="container">

                            <div class="icon">
                                &#9200;
                            </div>

                            <h1>Link Expired</h1>

                            <p>
                                This short URL is no longer available
                                because its expiration time has passed.
                            </p>

                            <a href="__FRONTEND_URL__">
                                Create a New Short URL
                            </a>

                        </div>

                    </body>

                    </html>
                    """;

            expiredPage = expiredPage.replace(
                    "__FRONTEND_URL__",
                    frontendUrl
            );

            return ResponseEntity
                    .status(HttpStatus.GONE)
                    .contentType(MediaType.TEXT_HTML)
                    .body(expiredPage);
        }
    }
}