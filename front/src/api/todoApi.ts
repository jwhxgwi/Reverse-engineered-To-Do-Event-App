import { Todo } from '../types/todo';

const BASE_URL = 'http://localhost:8080/api/v1/todos';

interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
  total?: number;
  deleted_count?: number;
}

/**
 * 获取待办事项列表
 * @param completed 筛选条件：true=已完成，false=未完成，不传=全部
 */
export async function fetchTodos(completed?: boolean): Promise<Todo[]> {
  const params = completed !== undefined ? `?completed=${completed}` : '';
  const res = await fetch(`${BASE_URL}${params}`);
  if (!res.ok) throw new Error('Failed to fetch todos');
  const json: ApiResponse<Todo[]> = await res.json();
  return json.data;
}

/**
 * 创建新的待办事项
 * @param title 待办内容
 */
export async function createTodo(title: string): Promise<Todo> {
  const res = await fetch(BASE_URL, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ title }),
  });
  if (!res.ok) throw new Error('Failed to create todo');
  const json: ApiResponse<Todo> = await res.json();
  return json.data;
}

/**
 * 更新待办事项（标记完成/未完成 或 修改标题）
 * @param id 待办 ID
 * @param data 更新数据
 */
export async function updateTodo(
  id: number,
  data: { title?: string; completed?: boolean }
): Promise<Todo> {
  const res = await fetch(`${BASE_URL}/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  if (!res.ok) throw new Error('Failed to update todo');
  const json: ApiResponse<Todo> = await res.json();
  return json.data;
}

/**
 * 删除单条待办事项
 * @param id 待办 ID
 */
export async function deleteTodo(id: number): Promise<void> {
  const res = await fetch(`${BASE_URL}/${id}`, {
    method: 'DELETE',
  });
  if (!res.ok) throw new Error('Failed to delete todo');
}

/**
 * 清除所有已完成的待办事项
 */
export async function deleteCompletedTodos(): Promise<{ deleted_count: number }> {
  const res = await fetch(`${BASE_URL}/completed`, {
    method: 'DELETE',
  });
  if (!res.ok) throw new Error('Failed to delete completed todos');
  return res.json();
}

/**
 * 清除所有待办事项
 */
export async function deleteAllTodos(): Promise<{ deleted_count: number }> {
  const res = await fetch(`${BASE_URL}/all`, {
    method: 'DELETE',
  });
  if (!res.ok) throw new Error('Failed to delete all todos');
  return res.json();
}
