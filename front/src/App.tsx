import React, { useState, useEffect, useCallback, useMemo } from 'react';
import { Todo, FilterType } from './types/todo';
import {
  fetchTodos,
  createTodo,
  updateTodo,
  deleteTodo,
  deleteCompletedTodos,
  deleteAllTodos,
} from './api/todoApi';
import TodoForm from './components/TodoForm';
import TodoFilter from './components/TodoFilter';
import TodoList from './components/TodoList';
import './App.css';

const App: React.FC = () => {
  const [todos, setTodos] = useState<Todo[]>([]);
  const [filter, setFilter] = useState<FilterType>('all');
  const [error, setError] = useState<string | null>(null);

  // 加载待办列表
  const loadTodos = useCallback(async () => {
    try {
      setError(null);
      const data = await fetchTodos();
      setTodos(data);
    } catch (err) {
      setError('无法加载待办事项，请确保后端服务已启动');
      console.error(err);
    }
  }, []);

  useEffect(() => {
    loadTodos();
  }, [loadTodos]);

  // 添加待办
  const handleAdd = async (title: string) => {
    try {
      setError(null);
      const newTodo = await createTodo(title);
      setTodos((prev) => [newTodo, ...prev]);
    } catch (err) {
      setError('添加失败，请重试');
      console.error(err);
    }
  };

  // 切换完成状态
  const handleToggle = async (id: number, completed: boolean) => {
    try {
      setError(null);
      const updated = await updateTodo(id, { completed });
      setTodos((prev) => prev.map((t) => (t.id === id ? updated : t)));
    } catch (err) {
      setError('更新失败，请重试');
      console.error(err);
    }
  };

  // 删除单条
  const handleDelete = async (id: number) => {
    try {
      setError(null);
      await deleteTodo(id);
      setTodos((prev) => prev.filter((t) => t.id !== id));
    } catch (err) {
      setError('删除失败，请重试');
      console.error(err);
    }
  };

  // 清除已完成
  const handleClearCompleted = async () => {
    try {
      setError(null);
      await deleteCompletedTodos();
      setTodos((prev) => prev.filter((t) => !t.completed));
    } catch (err) {
      setError('清除失败，请重试');
      console.error(err);
    }
  };

  // 清除全部
  const handleClearAll = async () => {
    try {
      setError(null);
      await deleteAllTodos();
      setTodos([]);
    } catch (err) {
      setError('清除失败，请重试');
      console.error(err);
    }
  };

  // 根据筛选条件过滤列表
  const filteredTodos = useMemo(() => {
    if (filter === 'all') return todos;
    if (filter === 'active') return todos.filter((t) => !t.completed);
    return todos.filter((t) => t.completed);
  }, [todos, filter]);

  const hasCompleted = todos.some((t) => t.completed);
  const hasTodos = todos.length > 0;

  return (
    <div className="app-container">
      <TodoForm onAdd={handleAdd} />

      {error && <div className="error-message">{error}</div>}

      <TodoFilter
        filter={filter}
        onFilterChange={setFilter}
        onClearCompleted={handleClearCompleted}
        onClearAll={handleClearAll}
        hasCompleted={hasCompleted}
        hasTodos={hasTodos}
      />

      <TodoList
        todos={filteredTodos}
        onToggle={handleToggle}
        onDelete={handleDelete}
      />

      <footer className="todo-footer">
        <span>
          共 {todos.length} 项，未完成 {todos.filter((t) => !t.completed).length} 项
        </span>
      </footer>
    </div>
  );
};

export default App;
