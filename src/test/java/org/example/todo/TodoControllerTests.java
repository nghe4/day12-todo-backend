package org.example.todo;

import org.example.todo.entity.Todo;
import org.example.todo.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class TodoControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TodoRepository todoRepository;

    @BeforeEach
    void setUp() {
        todoRepository.deleteAll();
    }

    @Test
    void should_response_empty_list_when_get_with_no_todo() throws Exception {
        MockHttpServletRequestBuilder request = get("/todos")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void should_response_one_todo_when_get_with_one_todo() throws Exception {
        Todo todo = new Todo(null, "Buy milk", false);
        todoRepository.save(todo);
        MockHttpServletRequestBuilder request = get("/todos")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").isNotEmpty())
                .andExpect(jsonPath("$[0].text").value(todo.getText()))
                .andExpect(jsonPath("$[0].done").value(todo.isDone()));
    }

    @Test
    void should_response_201_when_post_one_todo() throws Exception {
        String postBody = """
                {
                    "text": "Buy milk",
                    "done": false
                }
                """;
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(postBody);

        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.text").value("Buy milk"))
                .andExpect(jsonPath("$.done").value(false));
    }

    @Test
    void should_response_422_when_post_one_todo_with_empty_text() throws Exception {
        String postBody = """
                {
                    "text": "",
                    "done": false
                }
                """;
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(postBody);

        mockMvc.perform(request)
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void should_response_422_when_post_one_todo_with_missing_text_field() throws Exception {
        String postBody = """
                {
                    "done": false
                }
                """;
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(postBody);

        mockMvc.perform(request)
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void should_ignore_id_field_when_post_one_todo() throws Exception {
        String postBody = """
                {
                    "id": "123",
                    "text": "Buy milk",
                    "done": false
                }
                """;
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(postBody);

        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.id").value(org.hamcrest.Matchers.not("123")))
                .andExpect(jsonPath("$.text").value("Buy milk"))
                .andExpect(jsonPath("$.done").value(false));
    }

    @Test
    void should_response_200_when_put_one_todo() throws Exception {
        Todo todo = new Todo(null, "Buy milk", false);
        todo = todoRepository.save(todo);
        String putBody = """
                {
                    "id": "%s",
                    "text": "Buy bread",
                    "done": true
                }
                """.formatted(todo.getId());
        MockHttpServletRequestBuilder request = put("/todos/" + todo.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(putBody);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(todo.getId()))
                .andExpect(jsonPath("$.text").value("Buy bread"))
                .andExpect(jsonPath("$.done").value(true));
    }

    @Test
    void should_ignore_surplus_id_field_when_put_one_todo() throws Exception {
        Todo todo = new Todo(null, "Buy milk", false);
        todo = todoRepository.save(todo);
        String putBody = """
                {
                    "id": "123",
                    "text": "Buy bread",
                    "done": true
                }
                """;
        MockHttpServletRequestBuilder request = put("/todos/" + todo.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(putBody);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(todo.getId()))
                .andExpect(jsonPath("$.text").value("Buy bread"))
                .andExpect(jsonPath("$.done").value(true));
    }

    @Test
    void should_response_404_when_put_one_todo_with_not_exist_id() throws Exception {
        String putBody = """
                {
                    "id": "999",
                    "text": "Buy bread",
                    "done": true
                }
                """;
        MockHttpServletRequestBuilder request = put("/todos/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(putBody);

        mockMvc.perform(request)
                .andExpect(status().isNotFound());
    }

    @Test
    void should_allow_cors() throws Exception {
        MockHttpServletRequestBuilder request = options("/todos")
                .header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "POST", "GET", "PUT", "DELETE");

        mockMvc.perform(request)
                .andExpect(status().isOk());
    }

    @Test
    void should_response_422_when_put_one_todo_with_incomplete_payload() throws Exception {
        Todo todo = new Todo(null, "Buy milk", false);
        todo = todoRepository.save(todo);
        String putBody = """
                {}
                """;
        MockHttpServletRequestBuilder request = put("/todos/" + todo.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(putBody);

        mockMvc.perform(request)
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void should_response_204_when_delete_one_todo() throws Exception {
        Todo todo = new Todo(null, "Buy milk", false);
        todo = todoRepository.save(todo);
        MockHttpServletRequestBuilder request = delete("/todos/" + todo.getId())
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isNoContent());
    }

    @Test
    void should_response_404_when_delete_non_exist_one_todo() throws Exception {
        MockHttpServletRequestBuilder request = delete("/todos/999")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isNotFound());
    }
}
