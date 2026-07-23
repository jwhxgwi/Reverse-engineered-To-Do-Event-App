/** 待办事项数据类型 */
export interface Todo {
  id: number;
  title: string;
  completed: boolean;
  created_at: string;
  updated_at: string;
}

/** 筛选条件类型 */
export type FilterType = 'all' | 'active' | 'completed';
