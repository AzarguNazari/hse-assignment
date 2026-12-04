import axios, { type AxiosRequestConfig } from 'axios';

const API_BASE = import.meta.env.VITE_API_BASE ?? '/api';

const apiClient = axios.create({
  baseURL: API_BASE,
  headers: {
    Accept: 'application/json',
    'Content-Type': 'application/json',
  },
});

export class ApiError extends Error {
  readonly status: number;
  readonly fieldErrors: Record<string, string>;

  constructor(message: string, status: number, fieldErrors: Record<string, string> = {}) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

interface ProblemBody {
  detail?: string;
  title?: string;
  errors?: Record<string, string>;
}

export async function request<T>(path: string, config: AxiosRequestConfig = {}): Promise<T> {
  try {
    const response = await apiClient.request<T>({ url: path, ...config });
    return response.data;
  } catch (error) {
    if (axios.isAxiosError<ProblemBody>(error)) {
      const status = error.response?.status ?? 0;
      const body = error.response?.data ?? {};
      throw new ApiError(
        body.detail ?? body.title ?? error.message ?? `Request failed with status ${status}`,
        status,
        body.errors ?? {},
      );
    }
    throw error;
  }
}
