"use client";

import { createContext, useCallback, useEffect, useState, ReactNode } from "react";
import { login as loginApi } from "@/services/authService";
import { getEmployeeByUserId } from "@/services/employeeService";
import { getAccessToken, setTokens } from "@/services/apiClient";

interface AuthUser {
  userId: number;
  username: string;
  fullName: string;
  roles: string[];
  permissions: string[];
  employeeId: number | null;
}

interface AuthContextValue {
  user: AuthUser | null;
  loading: boolean;
  login: (username: string, password: string) => Promise<void>;
  logout: () => void;
  hasPermission: (code: string) => boolean;
}

export const AuthContext = createContext<AuthContextValue>({
  user: null,
  loading: true,
  login: async () => {},
  logout: () => {},
  hasPermission: () => false,
});

const USER_KEY = "hr_attendance_user";

async function resolveEmployeeId(userId: number): Promise<number | null> {
  try {
    const employee = await getEmployeeByUserId(userId);
    return employee.id;
  } catch {
    // Not every user (e.g. a pure ADMIN account) has an employee profile.
    return null;
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = getAccessToken();
    const raw = typeof window !== "undefined" ? window.localStorage.getItem(USER_KEY) : null;
    if (token && raw) {
      try {
        setUser(JSON.parse(raw));
      } catch {
        // ignore parse failure
      }
    }
    setLoading(false);
  }, []);

  const login = useCallback(async (username: string, password: string) => {
    const response = await loginApi(username, password);
    setTokens(response.accessToken, response.refreshToken);
    const employeeId = await resolveEmployeeId(response.userId);
    const authUser: AuthUser = {
      userId: response.userId,
      username: response.username,
      fullName: response.fullName,
      roles: response.roles,
      permissions: response.permissions,
      employeeId,
    };
    window.localStorage.setItem(USER_KEY, JSON.stringify(authUser));
    setUser(authUser);
  }, []);

  const logout = useCallback(() => {
    setTokens(null, null);
    window.localStorage.removeItem(USER_KEY);
    setUser(null);
  }, []);

  const hasPermission = useCallback((code: string) => user?.permissions.includes(code) ?? false, [user]);

  return (
    <AuthContext.Provider value={{ user, loading, login, logout, hasPermission }}>{children}</AuthContext.Provider>
  );
}
