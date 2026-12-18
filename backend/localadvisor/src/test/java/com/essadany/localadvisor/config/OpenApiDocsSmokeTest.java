package com.essadany.localadvisor.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocsSmokeTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void apiDocsExposeOpenApiDocument() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.paths['/api/v1/places']").exists());
    }

    @Test
    void apiDocsDescribeResponseContract() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.schemas.PlaceResponse.required", containsInAnyOrder(
                        "id", "name", "address", "city", "country", "website", "phone", "zip",
                        "description", "ratingAvg", "ratingCount", "category", "createdAt", "updatedAt")))
                .andExpect(jsonPath("$.components.schemas.PlaceResponse.properties.ratingCount.type").value("integer"))
                .andExpect(jsonPath("$.components.schemas.PlaceResponse.properties.ratingAvg.type", hasItem("null")))
                .andExpect(jsonPath("$.components.schemas.CategoryResponse.required", containsInAnyOrder(
                        "id", "name", "description", "icon")))
                .andExpect(jsonPath("$.components.schemas.CategoryResponse.properties.description.type", hasItem("null")))
                .andExpect(jsonPath("$.components.schemas.PageResponsePlaceResponse.required", containsInAnyOrder(
                        "content", "page", "size", "totalElements", "totalPages", "sort")))
                .andExpect(jsonPath("$.components.schemas.PlaceRequest.properties.country.type", hasItem("null")));
    }

    @Test
    void apiDocsDescribeSuccessStatusesAndPublicEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/auth/register'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/categories'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/categories/{id}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/places'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/places/{id}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/reviews'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/images'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/categories'].get.security", hasSize(0)))
                .andExpect(jsonPath("$.paths['/api/v1/places'].get.security", hasSize(0)))
                .andExpect(jsonPath("$.paths['/api/v1/reviews'].get.security", hasSize(0)))
                .andExpect(jsonPath("$.paths['/api/v1/images'].get.security", hasSize(0)));
    }
}
