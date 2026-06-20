package com.lubodi.shortlink.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request body for creating a short link.
 */
public record CreateLinkRequest(

        @NotBlank(message = "url must not be blank")
        @Size(max = 2048, message = "url must be at most 2048 characters")
        @Pattern(
                regexp = "^https?://.+",
                message = "url must start with http:// or https://"
        )
        String url
) {
}
