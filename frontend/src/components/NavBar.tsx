"use client";

import Link from "next/link";
import { useAuth } from "@/hooks/useAuth";

export default function NavBar() {
  const { user, logout, hasPermission } = useAuth();
  if (!user) return null;

  return (
    <nav className="border-b border-gray-200 bg-white px-6 py-3 flex items-center justify-between">
      <div className="flex items-center gap-6">
        <span className="font-semibold text-gray-900">HR Attendance</span>
        <Link href="/" className="text-sm text-gray-600 hover:text-gray-900">Dashboard</Link>
        <Link href="/leave" className="text-sm text-gray-600 hover:text-gray-900">Leave</Link>
        <Link href="/overtime" className="text-sm text-gray-600 hover:text-gray-900">Overtime</Link>
        {hasPermission("REPORT_VIEW") && (
          <Link href="/reports" className="text-sm text-gray-600 hover:text-gray-900">Reports</Link>
        )}
      </div>
      <div className="flex items-center gap-4 text-sm text-gray-600">
        <span>{user.fullName} ({user.roles.join(", ")})</span>
        <button onClick={logout} className="rounded bg-gray-100 px-3 py-1 hover:bg-gray-200">Log out</button>
      </div>
    </nav>
  );
}
