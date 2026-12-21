package learning.tasks;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests: load real Spring beans and make simulated HTTP requests
 * through MVC (no listening server). Test the public API, not internal methods.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TaskApiTest {
    @Autowired MockMvc mvc;
    @Autowired TaskRepository repository;

    /** Each test starts with no tasks, so test order does not affect results. */
    @BeforeEach void clear() { repository.clear(); }

    /** Helper creates one task and returns its Location for later requests. */
    private String createTask(String title) throws Exception {
        return mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "\",\"description\":\"Study REST\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andReturn().getResponse().getHeader("Location");
    }

    @Test void createAndGet() throws Exception {
        String path = createTask(" Learn Spring ");
        mvc.perform(get(path)).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Learn Spring"))
                .andExpect(jsonPath("$.description").value("Study REST"));
    }

    @Test void updateAndFilter() throws Exception {
        String path = createTask("Practice");
        createTask("Another");
        mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Completed\",\"status\":\"DONE\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DONE"))
                .andExpect(jsonPath("$.description").value(""));
        mvc.perform(get("/api/tasks").param("status", "DONE"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Completed"));
        mvc.perform(get("/api/tasks")).andExpect(jsonPath("$.length()").value(2));
    }

    @Test void deleteThenGetReturnsNotFound() throws Exception {
        String path = createTask("Delete me");
        mvc.perform(delete(path)).andExpect(status().isNoContent());
        mvc.perform(get(path)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
        mvc.perform(delete(path)).andExpect(status().isNotFound());
    }

    @Test void invalidTitleReturnsFieldError() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\" \"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.title").exists());
        mvc.perform(get("/api/tasks")).andExpect(jsonPath("$.length()").value(0));
    }

    @Test void invalidJsonAndQueryReturnBadRequest() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("BAD_REQUEST"));
        mvc.perform(get("/api/tasks").param("status", "INVALID"))
                .andExpect(status().isBadRequest());
    }

    @Test void updateRequiresStatusAndExistingId() throws Exception {
        String path = createTask("Existing");
        mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"No status\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.status").exists());
        mvc.perform(put("/api/tasks/999999").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Missing\",\"status\":\"DONE\"}"))
                .andExpect(status().isNotFound());
    }
}
