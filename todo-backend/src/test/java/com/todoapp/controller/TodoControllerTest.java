package com.todoapp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todoapp.dto.TodoRequest;
import com.todoapp.dto.TodoResponse;
import com.todoapp.exception.ResourceNotFoundException;
import com.todoapp.service.TodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TodoController.class)
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TodoService todoService;

    private TodoResponse todoResponse1;
    private TodoResponse todoResponse2;
    private TodoRequest createRequest;
    private TodoRequest updateRequest;

    @BeforeEach
    void setUp() {
        LocalDateTime now = LocalDateTime.now();

        todoResponse1 = TodoResponse.builder()
                .id(1L)
                .title("学习React")
                .description("完成React基础教程")
                .completed(false)
                .priority(1)
                .createdAt(now)
                .updatedAt(now)
                .build();

        todoResponse2 = TodoResponse.builder()
                .id(2L)
                .title("学习Spring Boot")
                .description("完成Spring Boot教程")
                .completed(true)
                .priority(2)
                .createdAt(now)
                .updatedAt(now)
                .build();

        createRequest = TodoRequest.builder()
                .title("新的待办事项")
                .description("描述信息")
                .priority(0)
                .build();

        updateRequest = TodoRequest.builder()
                .title("更新的标题")
                .description("更新的描述")
                .completed(true)
                .priority(2)
                .build();
    }

    @Test
    @DisplayName("GET /api/v1/todos - 获取所有待办事项")
    void getAllTodos_ReturnsTodoList() throws Exception {
        List<TodoResponse> todos = Arrays.asList(todoResponse1, todoResponse2);
        when(todoService.getTotalCount(any())).thenReturn(2L);
        when(todoService.getAllTodos(any(), anyInt(), anyInt())).thenReturn(todos);

        mockMvc.perform(get("/api/v1/todos")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.message", is("success")))
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].title", is("学习React")))
                .andExpect(jsonPath("$.data[1].title", is("学习Spring Boot")));
    }

    @Test
    @DisplayName("GET /api/v1/todos?completed=true - 过滤已完成")
    void getAllTodos_FilterByCompleted_ReturnsFilteredList() throws Exception {
        when(todoService.getTotalCount(true)).thenReturn(1L);
        when(todoService.getAllTodos(eq(true), anyInt(), anyInt())).thenReturn(Arrays.asList(todoResponse2));

        mockMvc.perform(get("/api/v1/todos")
                        .param("completed", "true")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.total", is(1)))
                .andExpect(jsonPath("$.data[0].completed", is(true)));
    }

    @Test
    @DisplayName("GET /api/v1/todos?limit=1&offset=0 - 分页")
    void getAllTodos_WithPagination_ReturnsPaginatedList() throws Exception {
        when(todoService.getTotalCount(any())).thenReturn(2L);
        when(todoService.getAllTodos(any(), eq(1), eq(0))).thenReturn(Arrays.asList(todoResponse1));

        mockMvc.perform(get("/api/v1/todos")
                        .param("limit", "1")
                        .param("offset", "0")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)));
    }

    @Test
    @DisplayName("POST /api/v1/todos - 创建待办事项")
    void createTodo_ValidRequest_ReturnsCreated() throws Exception {
        TodoResponse createdResponse = TodoResponse.builder()
                .id(3L)
                .title("新的待办事项")
                .description("描述信息")
                .completed(false)
                .priority(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(todoService.createTodo(any(TodoRequest.class))).thenReturn(createdResponse);

        mockMvc.perform(post("/api/v1/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code", is(201)))
                .andExpect(jsonPath("$.message", is("Todo created successfully")))
                .andExpect(jsonPath("$.data.title", is("新的待办事项")))
                .andExpect(jsonPath("$.data.completed", is(false)));
    }

    @Test
    @DisplayName("POST /api/v1/todos - 请求体为空标题时返回400")
    void createTodo_EmptyTitle_ReturnsBadRequest() throws Exception {
        TodoRequest invalidRequest = TodoRequest.builder()
                .title("")
                .build();

        mockMvc.perform(post("/api/v1/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/v1/todos/{todoId} - 更新待办事项")
    void updateTodo_ExistingId_ReturnsUpdated() throws Exception {
        TodoResponse updatedResponse = TodoResponse.builder()
                .id(1L)
                .title("更新的标题")
                .description("更新的描述")
                .completed(true)
                .priority(2)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(todoService.updateTodo(eq(1L), any(TodoRequest.class))).thenReturn(updatedResponse);

        mockMvc.perform(put("/api/v1/todos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.message", is("Todo updated successfully")))
                .andExpect(jsonPath("$.data.title", is("更新的标题")))
                .andExpect(jsonPath("$.data.completed", is(true)));
    }

    @Test
    @DisplayName("PUT /api/v1/todos/{todoId} - 不存在的ID返回404")
    void updateTodo_NonExistingId_ReturnsNotFound() throws Exception {
        when(todoService.updateTodo(eq(999L), any(TodoRequest.class)))
                .thenThrow(new ResourceNotFoundException("Todo not found", "Todo with id 999 does not exist"));

        mockMvc.perform(put("/api/v1/todos/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is(404)))
                .andExpect(jsonPath("$.message", is("Todo not found")))
                .andExpect(jsonPath("$.detail", is("Todo with id 999 does not exist")));
    }

    @Test
    @DisplayName("DELETE /api/v1/todos/{todoId} - 删除待办事项")
    void deleteTodo_ExistingId_ReturnsSuccess() throws Exception {
        doNothing().when(todoService).deleteTodo(1L);

        mockMvc.perform(delete("/api/v1/todos/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.message", is("Todo deleted successfully")));
    }

    @Test
    @DisplayName("DELETE /api/v1/todos/{todoId} - 不存在的ID返回404")
    void deleteTodo_NonExistingId_ReturnsNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Todo not found", "Todo with id 999 does not exist"))
                .when(todoService).deleteTodo(999L);

        mockMvc.perform(delete("/api/v1/todos/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is(404)));
    }

    @Test
    @DisplayName("PATCH /api/v1/todos/{todoId}/toggle - 切换完成状态")
    void toggleTodo_ExistingId_ReturnsToggled() throws Exception {
        TodoResponse toggledResponse = TodoResponse.builder()
                .id(1L)
                .completed(true)
                .updatedAt(LocalDateTime.now())
                .build();

        when(todoService.toggleTodo(1L)).thenReturn(toggledResponse);

        mockMvc.perform(patch("/api/v1/todos/1/toggle")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.message", is("Todo status toggled successfully")))
                .andExpect(jsonPath("$.data.completed", is(true)));
    }

    @Test
    @DisplayName("DELETE /api/v1/todos/completed - 批量删除已完成项")
    void deleteCompleted_ReturnsDeletedCount() throws Exception {
        when(todoService.deleteAllCompleted()).thenReturn(5);

        mockMvc.perform(delete("/api/v1/todos/completed")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.message", is("Completed todos deleted successfully")))
                .andExpect(jsonPath("$.deleted_count", is(5)));
    }

    @Test
    @DisplayName("DELETE /api/v1/todos/all - 清空所有待办事项")
    void deleteAll_ReturnsDeletedCount() throws Exception {
        when(todoService.deleteAll()).thenReturn(10);

        mockMvc.perform(delete("/api/v1/todos/all")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.message", is("All todos deleted successfully")))
                .andExpect(jsonPath("$.deleted_count", is(10)));
    }
}
