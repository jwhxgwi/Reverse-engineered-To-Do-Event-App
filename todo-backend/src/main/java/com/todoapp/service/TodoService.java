package com.todoapp.service;

import com.todoapp.dto.TodoRequest;
import com.todoapp.dto.TodoResponse;
import com.todoapp.entity.Todo;
import com.todoapp.exception.ResourceNotFoundException;
import com.todoapp.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TodoService {

    private final TodoRepository todoRepository;

    /**
     * 获取所有待办事项，支持过滤和分页
     */
    public List<TodoResponse> getAllTodos(Boolean completed, int limit, int offset) {
        List<Todo> todos;

        if (completed != null) {
            todos = todoRepository.findByCompleted(completed);
        } else {
            todos = todoRepository.findAll();
        }

        // 手动分页
        int total = todos.size();
        int fromIndex = Math.min(offset, total);
        int toIndex = Math.min(offset + limit, total);
        todos = todos.subList(fromIndex, toIndex);

        return todos.stream()
                .map(this::toTodoResponse)
                .collect(Collectors.toList());
    }

    /**
     * 获取待办事项总数
     */
    public long getTotalCount(Boolean completed) {
        if (completed != null) {
            return todoRepository.countByCompleted(completed);
        }
        return todoRepository.count();
    }

    /**
     * 根据ID获取待办事项
     */
    public TodoResponse getTodoById(Long id) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo not found", "Todo with id " + id + " does not exist"));
        return toTodoResponse(todo);
    }

    /**
     * 创建待办事项
     */
    public TodoResponse createTodo(TodoRequest request) {
        Todo todo = Todo.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .completed(request.getCompleted() != null ? request.getCompleted() : false)
                .priority(request.getPriority() != null ? request.getPriority() : 0)
                .dueDate(request.getDueDate())
                .build();

        Todo savedTodo = todoRepository.save(todo);
        return toTodoResponse(savedTodo);
    }

    /**
     * 更新待办事项
     */
    public TodoResponse updateTodo(Long id, TodoRequest request) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo not found", "Todo with id " + id + " does not exist"));

        todo.setTitle(request.getTitle());
        if (request.getDescription() != null) {
            todo.setDescription(request.getDescription());
        }
        if (request.getCompleted() != null) {
            todo.setCompleted(request.getCompleted());
        }
        if (request.getPriority() != null) {
            todo.setPriority(request.getPriority());
        }
        todo.setDueDate(request.getDueDate());

        Todo updatedTodo = todoRepository.save(todo);
        return toTodoResponse(updatedTodo);
    }

    /**
     * 删除待办事项
     */
    @Transactional
    public void deleteTodo(Long id) {
        if (!todoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Todo not found", "Todo with id " + id + " does not exist");
        }
        todoRepository.deleteById(id);
    }

    /**
     * 切换待办事项完成状态
     */
    public TodoResponse toggleTodo(Long id) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo not found", "Todo with id " + id + " does not exist"));

        todo.setCompleted(!todo.getCompleted());
        Todo updatedTodo = todoRepository.save(todo);

        return toTodoResponse(updatedTodo);
    }

    /**
     * 批量删除已完成项
     */
    @Transactional
    public int deleteAllCompleted() {
        return todoRepository.deleteAllCompleted();
    }

    /**
     * 清空所有待办事项
     */
    @Transactional
    public int deleteAll() {
        long count = todoRepository.count();
        todoRepository.deleteAll();
        return (int) count;
    }

    /**
     * 实体转响应DTO
     */
    private TodoResponse toTodoResponse(Todo todo) {
        return TodoResponse.builder()
                .id(todo.getId())
                .title(todo.getTitle())
                .description(todo.getDescription())
                .completed(todo.getCompleted())
                .createdAt(todo.getCreatedAt())
                .updatedAt(todo.getUpdatedAt())
                .priority(todo.getPriority())
                .dueDate(todo.getDueDate())
                .build();
    }
}
