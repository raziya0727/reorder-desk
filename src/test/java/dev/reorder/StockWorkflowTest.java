package dev.reorder;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:inventory;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class StockWorkflowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test void createCountAndReadBack() throws Exception {
        var result = mvc.perform(post("/api/items").contentType("application/json")
            .content("{\"name\":\"Packing tape\",\"quantity\":3,\"reorderPoint\":3}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.reorderNeeded").value(true)).andReturn();
        long id = json.readTree(result.getResponse().getContentAsString()).get("id").asLong();
        mvc.perform(patch("/api/items/{id}", id).contentType("application/json").content("{\"quantity\":9}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.reorderNeeded").value(false));
        mvc.perform(get("/api/items")).andExpect(status().isOk()).andExpect(jsonPath("$[0].quantity").value(9));
    }

    @Test void invalidAndMissingItems() throws Exception {
        mvc.perform(post("/api/items").contentType("application/json")
            .content("{\"name\":\" \",\"quantity\":-1}")).andExpect(status().isBadRequest());
        mvc.perform(patch("/api/items/99999").contentType("application/json").content("{\"quantity\":1}"))
            .andExpect(status().isNotFound());
    }

    @Test void browserEntryPoint() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/app.js")).andExpect(status().isOk());
    }
}
