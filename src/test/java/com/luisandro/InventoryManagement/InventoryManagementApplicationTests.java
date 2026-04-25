package com.luisandro.InventoryManagement;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class InventoryManagementApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void inventoryFlowWorks() throws Exception {
        String adminToken = login("admin@inventory.local", "ChangeMe123!");

        Long categoryId = createCategory(adminToken, "Hardware");
        Long supplierId = createSupplier(adminToken, "ACME Supplies");
        Long productId = createProduct(adminToken, categoryId, supplierId);

        mockMvc.perform(post("/api/stock-movements")
                        .header("Authorization", bearer(adminToken))
                        .header("Idempotency-Key", "movement-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productId":%d,"movementType":"STOCK_IN","quantity":5,"reason":"restock"}
                                """.formatted(productId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultingQuantity").value(15));

        mockMvc.perform(get("/api/products/low-stock")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mockMvc.perform(put("/api/products/{id}", productId)
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sku":"SKU-001",
                                  "name":"Laptop Pro",
                                  "description":"Updated",
                                  "categoryId":%d,
                                  "supplierId":%d,
                                  "unitPrice":1500.00,
                                  "quantityOnHand":15,
                                  "reorderLevel":4
                                }
                                """.formatted(categoryId, supplierId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Laptop Pro"));
    }

    private String login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(email, password)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
    }

    private Long createCategory(String token, String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/categories")
                        .header("Authorization", bearer(token))
                        .header("Idempotency-Key", "category-" + name)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s","description":"Category"}
                                """.formatted(name)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private Long createSupplier(String token, String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/suppliers")
                        .header("Authorization", bearer(token))
                        .header("Idempotency-Key", "supplier-" + name)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s","contactEmail":"supplier@example.com","contactPhone":"+212600000000"}
                                """.formatted(name)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private Long createProduct(String token, Long categoryId, Long supplierId) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/products")
                        .header("Authorization", bearer(token))
                        .header("Idempotency-Key", "product-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sku":"SKU-001",
                                  "name":"Laptop",
                                  "description":"Work laptop",
                                  "categoryId":%d,
                                  "supplierId":%d,
                                  "unitPrice":1200.00,
                                  "quantityOnHand":10,
                                  "reorderLevel":4
                                }
                                """.formatted(categoryId, supplierId)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
