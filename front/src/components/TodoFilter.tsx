import React from 'react';
import { FilterType } from '../types/todo';

interface TodoFilterProps {
  filter: FilterType;
  onFilterChange: (filter: FilterType) => void;
  onClearCompleted: () => Promise<void>;
  onClearAll: () => Promise<void>;
  hasCompleted: boolean;
  hasTodos: boolean;
}

const FILTER_OPTIONS: { value: FilterType; label: string }[] = [
  { value: 'all', label: '全部' },
  { value: 'active', label: '未完成' },
  { value: 'completed', label: '已完成' },
];

const TodoFilter: React.FC<TodoFilterProps> = ({
  filter,
  onFilterChange,
  onClearCompleted,
  onClearAll,
  hasCompleted,
  hasTodos,
}) => {
  const [loading, setLoading] = React.useState(false);

  const handleClearCompleted = async () => {
    setLoading(true);
    try {
      await onClearCompleted();
    } finally {
      setLoading(false);
    }
  };

  const handleClearAll = async () => {
    setLoading(true);
    try {
      await onClearAll();
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="todo-filter">
      <div className="filter-buttons">
        {FILTER_OPTIONS.map((opt) => (
          <button
            key={opt.value}
            className={`btn btn-filter ${filter === opt.value ? 'active' : ''}`}
            onClick={() => onFilterChange(opt.value)}
          >
            {opt.label}
          </button>
        ))}
      </div>
      <div className="action-buttons">
        <button
          className="btn btn-clear-completed"
          onClick={handleClearCompleted}
          disabled={loading || !hasCompleted}
        >
          🧹 清除已完成
        </button>
        <button
          className="btn btn-clear-all"
          onClick={handleClearAll}
          disabled={loading || !hasTodos}
        >
          🗑️ 清除全部
        </button>
      </div>
    </div>
  );
};

export default TodoFilter;
