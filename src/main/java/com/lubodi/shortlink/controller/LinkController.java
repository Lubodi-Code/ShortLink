package com.lubodi.shortlink.controller;

import com.lubodi.shortlink.dto.CreateLinkRequest;
import com.lubodi.shortlink.dto.LinkResponse;
import com.lubodi.shortlink.model.Link;
import com.lubodi.shortlink.service.LinkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/links")
@Tag(name = "Links", description = "Create short links and read their stats")
public class LinkController {

    private final LinkService service;

    public LinkController(LinkService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Create a short link",
            description = "Shortens a URL. If the URL was already shortened, the existing code is returned.")
    public ResponseEntity<LinkResponse> create(@Valid @RequestBody CreateLinkRequest request,
                                               HttpServletRequest httpRequest) {
        Link link = service.createOrGet(request.url());
        LinkResponse body = LinkResponse.from(link, baseUrl(httpRequest));
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @GetMapping("/{code}")
    @Operation(summary = "Get link stats",
            description = "Returns stats for a short link without counting a hit.")
    public LinkResponse stats(@PathVariable String code, HttpServletRequest httpRequest) {
        Link link = service.getStats(code);
        return LinkResponse.from(link, baseUrl(httpRequest));
    }

    /**
     * Builds the base URL (scheme + host + port) from the incoming request so the
     * shortUrl is never hardcoded.
     */
    static String baseUrl(HttpServletRequest request) {
        return UriComponentsBuilder.fromHttpUrl(request.getRequestURL().toString())
                .replacePath(null)
                .replaceQuery(null)
                .build()
                .toUriString();
    }
}
