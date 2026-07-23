package com.todoapp.service;

import com.todoapp.dto.TodoRequest;
import com.todoapp.dto.TodoResponse;
import com.todoapp.entity.Todo;
import com.todoapp.exception.ResourceNotFoundException;
import com.todoapp.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    private TodoRepository todoRepository;

    @InjectMocks
    private TodoService todoService;

    private Todo todo1;
    private Todo todo2;
    private TodoRequest createRequest;
    private TodoRequest updateRequest;

    @BeforeEach
    void setUp() {
        LocalDateTime now = LocalDateTime.now();

        todo1 = Todo.builder()
                .id(1L)
                .title("学习React")
                .description("完成React基础教程")
                .completed(false)
                .priority(1)
                .createdAt(now)
                .updatedAt(now)
                .build();

        todo2 = Todo.builder()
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
    @DisplayName("获取所有待办事项 - 无过滤条件")
    void getAllTodos_NoFilter_ReturnsAllTodos() {
        when(todoRepository.findAll()).thenReturn(Arrays.asList(todo1, todo2));

        List<TodoResponse> result = todoService.getAllTodos(null, 100, 0);

        assertEquals(2, result.size());
        assertEquals("学习React", result.get(0).getTitle());
        assertEquals("学习Spring Boot", result.get(1).getTitle());
        verify(todoRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("获取所有待办事项 - 按完成状态过滤")
    void getAllTodos_FilterByCompleted_ReturnsFilteredTodos() {
        when(todoRepository.findByCompleted(true)).thenReturn(Arrays.asList(todo2));

        List<TodoResponse> result = todoService.getAllTodos(true, 100, 0);

        assertEquals(1, result.size());
        assertTrue(result.get(0).getCompleted());
        verify(todoRepository, times(1)).findByCompleted(true);
    }

    @Test
    @DisplayName("获取所有待办事项 - 分页")
    void getAllTodos_WithPagination_ReturnsPaginatedTodos() {
        when(todoRepository.findAll()).thenReturn(Arrays.asList(todo1, todo2));

        List<TodoResponse> result = todoService.getAllTodos(null, 1, 0);

        assertEquals(1, result.size());
        assertEquals("学习React", result.get(0).getTitle());
    }

    @Test
    @DisplayName("获取待办事项总数 - 无过滤")
    void getTotalCount_NoFilter_ReturnsTotalCount() {
        when(todoRepository.count()).thenReturn(2L);

        long result = todoService.getTotalCount(null);

        assertEquals(2L, result);
        verify(todoRepository, times(1)).count();
    }

    @Test
    @DisplayName("获取待办事项总数 - 按完成状态过滤")
    void getTotalCount_FilterByCompleted_ReturnsFilteredCount() {
        when(todoRepository.countByCompleted(true)).thenReturn(1L);

        long result = todoService.getTotalCount(true);

        assertEquals(1L, result);
        verify(todoRepository, times(1)).countByCompleted(true);
    }

    @Test
    @DisplayName("根据ID获取待办事项 - 存在")
    void getTodoById_ExistingId_ReturnsTodo() {
        when(todoRepository.findById(1L)).thenReturn(Optional.of(todo1));

        TodoResponse result = todoService.getTodoById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("学习React", result.getTitle());
    }

    @Test
    @DisplayName("根据ID获取待办事项 - 不存在")
    void getTodoById_NonExistingId_ThrowsException() {
        when(todoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> todoService.getTodoById(999L));
    }

    @Test
    @DisplayName("创建待办事项")
    void createTodo_ValidRequest_ReturnsCreatedTodo() {
        Todo savedTodo = Todo.builder()
                .id(3L)
                .title(createRequest.getTitle())
                .description(createRequest.getDescription())
                .completed(false)
                .priority(createRequest.getPriority())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(todoRepository.save(any(Todo.class))).thenReturn(savedTodo);

        TodoResponse result = todoService.createTodo(createRequest);

        assertNotNull(result);
        assertEquals("新的待办事项", result.getTitle());
        assertEquals("描述信息", result.getDescription());
        assertFalse(result.getCompleted());
        assertEquals(0, result.getPriority());
        verify(todoRepository, times(1)).save(any(Todo.class));
    }

    @Test
    @DisplayName("更新待办事项 - 存在")
    void updateTodo_ExistingId_ReturnsUpdatedTodo() {
        when(todoRepository.findById(1L)).thenReturn(Optional.of(todo1));
        when(todoRepository.save(any(Todo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TodoResponse result = todoService.updateTodo(1L, updateRequest);

        assertNotNull(result);
        assertEquals("更新的标题", result.getTitle());
        assertEquals("更新的描述", result.getDescription());
        assertTrue(result.getCompleted());
        assertEquals(2, result.getPriority());
    }

    @Test
    @DisplayName("更新待办事项 - 不存在")
    void updateTodo_NonExistingId_ThrowsException() {
        when(todoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> todoService.updateTodo(999L, updateRequest));
    }

    @Test
    @DisplayName("删除待办事项 - 存在")
    void deleteTodo_ExistingId_DeletesSuccessfully() {
        when(todoRepository.existsById(1L)).thenReturn(true);
        doNothing().when(todoRepository).deleteById(1L);

        todoService.deleteTodo(1L);

        verify(todoRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("删除待办事项 - 不存在")
    void deleteTodo_NonExistingId_ThrowsException() {
        when(todoRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> todoService.deleteTodo(999L));
    }

    @Test
    @DisplayName("切换完成状态 - 从未完成到完成")
    void toggleTodo_FromIncompleteToComplete_TogglesStatus() {
        when(todoRepository.findById(1L)).thenReturn(Optional.of(todo1));
        when(todoRepository.save(any(Todo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TodoResponse result = todoService.toggleTodo(1L);

        assertNotNull(result);
        assertTrue(result.getCompleted());
    }

    @Test
    @DisplayName("切换完成状态 - 从完成到未完成")
    void toggleTodo_FromCompleteToIncomplete_TogglesStatus() {
        when(todoRepository.findById(2L)).thenReturn(Optional.of(todo2));
        when(todoRepository.save(any(Todo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TodoResponse result = todoService.toggleTodo(2L);

        assertNotNull(result);
        assertFalse(result.getCompleted());
    }

    @Test
    @DisplayName("切换完成状态 - 不存在")
    void toggleTodo_NonExistingId_ThrowsException() {
        when(todoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> todoService.toggleTodo(999L));
    }

    @Test
    @DisplayName("批量删除已完成项")
    void deleteAllCompleted_ReturnsDeletedCount() {
        when(todoRepository.deleteAllCompleted()).thenReturn(3);

        int result = todoService.deleteAllCompleted();

        assertEquals(3, result);
        verify(todoRepository, times(1)).deleteAllCompleted();
    }

    @Test
    @DisplayName("清空所有待办事项")
    void deleteAll_ReturnsDeletedCount() {
        when(todoRepository.count()).thenReturn(5L);
        doNothing().when(todoRepository).deleteAll();

        int result = todoService.deleteAll();

        assertEquals(5, result);
        verify(todoRepository, times(1)).deleteAll();
    }
}
