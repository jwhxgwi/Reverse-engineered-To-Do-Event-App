import React from 'react';
import { Todo } from '../types/todo';

interface TodoItemProps {
  todo: Todo;
  onToggle: (id: number, completed: boolean) => Promise<void>;
  onDelete: (id: number) => Promise<void>;
}

const TodoItem: React.FC<TodoItemProps> = ({ todo, onToggle, onDelete }) => {
  const [loading, setLoading] = React.useState(false);

  const handleToggle = async () => {
    setLoading(true);
    try {
      await onToggle(todo.id, !todo.completed);
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async () => {
    setLoading(true);
    try {
      await onDelete(todo.id);
    } finally {
      setLoading(false);
    }
  };

  return (
    <li className={`todo-item ${todo.completed ? 'completed' : ''}`}>
      <span className="todo-text">{todo.title}</span>
      <div className="todo-actions">
        <button
          className={`btn btn-complete ${todo.completed ? 'btn-undo' : ''}`}
          onClick={handleToggle}
          disabled={loading}
        >
          {todo.completed ? '↩️ 撤销' : '✅ 完成'}
        </button>
        <button
          className="btn btn-delete"
          onClick={handleDelete}
          disabled={loading}
        >
          🗑️ 删除
        </button>
      </div>
    </li>
  );
};

export default TodoItem;
