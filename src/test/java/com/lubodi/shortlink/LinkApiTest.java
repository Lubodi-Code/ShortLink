package com.lubodi.shortlink;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class LinkApiTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    private MockMvc mvc() {
        if (mockMvc == null) {
            mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        }
        return mockMvc;
    }

    @Test
    void createsShortLink() throws Exception {
        mvc().perform(post("/api/links")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://example.com/a/very/long/path\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code", notNullValue()))
                .andExpect(jsonPath("$.shortUrl", notNullValue()))
                .andExpect(jsonPath("$.originalUrl", is("https://example.com/a/very/long/path")))
                .andExpect(jsonPath("$.hits", is(0)))
                .andExpect(jsonPath("$.createdAt", notNullValue()));
    }

    @Test
    void rejectsInvalidUrl() throws Exception {
        mvc().perform(post("/api/links")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"not-a-valid-url\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.fields.url", notNullValue()));
    }

    @Test
    void redirectsAndCountsHit() throws Exception {
        // create
        MvcResult created = mvc().perform(post("/api/links")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://spring.io\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode body = objectMapper.readTree(created.getResponse().getContentAsString());
        String code = body.get("code").asText();

        // redirect (3xx) to the original URL
        mvc().perform(get("/" + code))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("https://spring.io"))
                .andExpect(header().string("Location", "https://spring.io"));

        // stats endpoint reflects hits == 1 and does NOT count an extra hit
        mvc().perform(get("/api/links/" + code))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hits", is(1)));
    }

    @Test
    void returns404ForUnknownCode() throws Exception {
        mvc().perform(get("/api/links/doesNotExist"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", notNullValue()));
    }
}
