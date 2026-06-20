package com.lubodi.shortlink.controller;

import com.lubodi.shortlink.model.Link;
import com.lubodi.shortlink.service.LinkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@Tag(name = "Redirect", description = "Public short-link redirection")
public class RedirectController {

    private final LinkService service;

    public RedirectController(LinkService service) {
        this.service = service;
    }

    @GetMapping("/{code}")
    @Operation(summary = "Redirect to the original URL",
            description = "Resolves a short code, increments its hit counter, and issues a 302 redirect.")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        Link link = service.resolveAndCountHit(code);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(link.getOriginalUrl()))
                .build();
    }
}
