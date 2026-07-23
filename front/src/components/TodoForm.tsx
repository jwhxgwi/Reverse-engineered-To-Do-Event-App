import React, { useState } from 'react';

interface TodoFormProps {
  onAdd: (title: string) => Promise<void>;
}

const TodoForm: React.FC<TodoFormProps> = ({ onAdd }) => {
  const [title, setTitle] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const trimmed = title.trim();
    if (!trimmed) return;

    setLoading(true);
    try {
      await onAdd(trimmed);
      setTitle('');
    } finally {
      setLoading(false);
    }
  };

  return (
    <header className="todo-header">
      <h1>📋 待办事项</h1>
      <form className="todo-form" onSubmit={handleSubmit}>
        <input
          type="text"
          className="todo-input"
          placeholder="输入新的待办事项..."
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          disabled={loading}
          maxLength={200}
        />
        <button type="submit" className="btn btn-add" disabled={loading || !title.trim()}>
          {loading ? '添加中...' : '➕ 添加'}
        </button>
      </form>
    </header>
  );
};

export default TodoForm;
