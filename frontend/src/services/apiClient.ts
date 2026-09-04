import { API_BASE_URL } from "@/utils/env";
import { ApiError } from "@/utils/apiError";
import { ApiErrorBody } from "@/types/api";

const ACCESS_TOKEN_KEY = "hr_attendance_access_token";
const REFRESH_TOKEN_KEY = "hr_attendance_refresh_token";

export function getAccessToken(): string | null {
  if (typeof window === "undefined") return null;
  return window.localStorage.getItem(ACCESS_TOKEN_KEY);
}

export function getRefreshToken(): string | null {
  if (typeof window === "undefined") return null;
  return window.localStorage.getItem(REFRESH_TOKEN_KEY);
}

export function setTokens(access: string | null, refresh: string | null) {
  if (typeof window === "undefined") return;
  if (access) window.localStorage.setItem(ACCESS_TOKEN_KEY, access);
  else window.localStorage.removeItem(ACCESS_TOKEN_KEY);
  if (refresh) window.localStorage.setItem(REFRESH_TOKEN_KEY, refresh);
  else window.localStorage.removeItem(REFRESH_TOKEN_KEY);
}

interface RequestOptions {
  method?: "GET" | "POST" | "PUT" | "PATCH" | "DELETE";
  body?: unknown;
  auth?: boolean;
  raw?: boolean;
}

/** Thin fetch wrapper - every call goes through the Spring Boot REST API. */
export async function apiFetch<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const { method = "GET", body, auth = true, raw = false } = options;
  const headers: Record<string, string> = {};
  if (!raw) headers["Content-Type"] = "application/json";

  if (auth) {
    const token = getAccessToken();
    if (token) headers["Authorization"] = `Bearer ${token}`;
  }

  const res = await fetch(`${API_BASE_URL}${path}`, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
    cache: "no-store",
  });

  if (!res.ok) {
    let errorBody: ApiErrorBody | null = null;
    try {
      errorBody = await res.json();
    } catch {
      // no JSON body
    }
    throw new ApiError(res.status, errorBody, `Request to ${path} failed with ${res.status}`);
  }

  const text = await res.text();
  if (text.length === 0) {
    return undefined as T;
  }
  return (raw ? text : JSON.parse(text)) as T;
}
