package com.todoapp.controller;

import com.todoapp.dto.ApiResponse;
import com.todoapp.dto.TodoRequest;
import com.todoapp.dto.TodoResponse;
import com.todoapp.service.TodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/todos")
@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;

    /**
     * 获取所有待办事项
     * GET /api/v1/todos?completed=true&limit=100&offset=0
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<TodoResponse>>> getAllTodos(
            @RequestParam(required = false) Boolean completed,
            @RequestParam(defaultValue = "100") int limit,
            @RequestParam(defaultValue = "0") int offset) {

        long total = todoService.getTotalCount(completed);
        List<TodoResponse> todos = todoService.getAllTodos(completed, limit, offset);

        ApiResponse<List<TodoResponse>> response = ApiResponse.success(200, "success", todos, total);
        return ResponseEntity.ok(response);
    }

    /**
     * 创建待办事项
     * POST /api/v1/todos
     */
    @PostMapping
    public ResponseEntity<ApiResponse<TodoResponse>> createTodo(@Valid @RequestBody TodoRequest request) {
        TodoResponse todo = todoService.createTodo(request);
        ApiResponse<TodoResponse> response = ApiResponse.success(201, "Todo created successfully", todo);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 更新待办事项
     * PUT /api/v1/todos/{todo_id}
     */
    @PutMapping("/{todoId}")
    public ResponseEntity<ApiResponse<TodoResponse>> updateTodo(
            @PathVariable Long todoId,
            @Valid @RequestBody TodoRequest request) {
        TodoResponse todo = todoService.updateTodo(todoId, request);
        ApiResponse<TodoResponse> response = ApiResponse.success(200, "Todo updated successfully", todo);
        return ResponseEntity.ok(response);
    }

    /**
     * 删除待办事项
     * DELETE /api/v1/todos/{todo_id}
     */
    @DeleteMapping("/{todoId}")
    public ResponseEntity<ApiResponse<Void>> deleteTodo(@PathVariable Long todoId) {
        todoService.deleteTodo(todoId);
        ApiResponse<Void> response = ApiResponse.success(200, "Todo deleted successfully", (Void) null);
        return ResponseEntity.ok(response);
    }

    /**
     * 标记完成/取消完成
     * PATCH /api/v1/todos/{todo_id}/toggle
     */
    @PatchMapping("/{todoId}/toggle")
    public ResponseEntity<ApiResponse<TodoResponse>> toggleTodo(@PathVariable Long todoId) {
        TodoResponse todo = todoService.toggleTodo(todoId);
        ApiResponse<TodoResponse> response = ApiResponse.success(200, "Todo status toggled successfully", todo);
        return ResponseEntity.ok(response);
    }

    /**
     * 批量删除已完成项
     * DELETE /api/v1/todos/completed
     */
    @DeleteMapping("/completed")
    public ResponseEntity<ApiResponse<Integer>> deleteCompleted() {
        int deletedCount = todoService.deleteAllCompleted();
        ApiResponse<Integer> response = ApiResponse.success(200, "Completed todos deleted successfully", deletedCount);
        return ResponseEntity.ok(response);
    }

    /**
     * 清空所有待办事项
     * DELETE /api/v1/todos/all
     */
    @DeleteMapping("/all")
    public ResponseEntity<ApiResponse<Integer>> deleteAll() {
        int deletedCount = todoService.deleteAll();
        ApiResponse<Integer> response = ApiResponse.success(200, "All todos deleted successfully", deletedCount);
        return ResponseEntity.ok(response);
    }
}
