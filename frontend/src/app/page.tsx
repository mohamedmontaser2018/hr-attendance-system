"use client";

import { useCallback, useEffect, useState } from "react";
import RequireAuth from "@/components/RequireAuth";
import ErrorBanner from "@/components/ErrorBanner";
import StatusBadge from "@/components/StatusBadge";
import { useAuth } from "@/hooks/useAuth";
import { ApiError } from "@/utils/apiError";
import { checkIn, checkOut, currentStatus, history } from "@/services/attendanceService";
import { AttendanceResponse } from "@/types/api";

function getPosition(): Promise<GeolocationPosition> {
  return new Promise((resolve, reject) => {
    if (!navigator.geolocation) {
      reject(new Error("Geolocation is not available in this browser."));
      return;
    }
    navigator.geolocation.getCurrentPosition(resolve, reject, { enableHighAccuracy: true, timeout: 10000 });
  });
}

function DashboardContent() {
  const { user } = useAuth();
  const [current, setCurrent] = useState<AttendanceResponse | null | undefined>(undefined);
  const [recent, setRecent] = useState<AttendanceResponse[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const load = useCallback(async () => {
    if (!user?.employeeId) return;
    setError(null);
    try {
      const [status, hist] = await Promise.all([
        currentStatus(user.employeeId),
        history(
          user.employeeId,
          new Date(Date.now() - 6 * 86400000).toISOString().slice(0, 10),
          new Date().toISOString().slice(0, 10)
        ),
      ]);
      setCurrent(status ?? null);
      setRecent(hist.sort((a, b) => b.workDate.localeCompare(a.workDate)));
    } catch (err) {
      setError(err instanceof ApiError ? err.userMessage : "Could not load attendance.");
    }
  }, [user?.employeeId]);

  useEffect(() => {
    load();
  }, [load]);

  async function handleCheckIn() {
    if (!user?.employeeId) return;
    setBusy(true);
    setError(null);
    try {
      const position = await getPosition();
      await checkIn(user.employeeId, position.coords.latitude, position.coords.longitude);
      await load();
    } catch (err) {
      setError(err instanceof ApiError ? err.userMessage : err instanceof Error ? err.message : "Check-in failed.");
    } finally {
      setBusy(false);
    }
  }

  async function handleCheckOut() {
    if (!user?.employeeId) return;
    setBusy(true);
    setError(null);
    try {
      const position = await getPosition();
      await checkOut(user.employeeId, position.coords.latitude, position.coords.longitude);
      await load();
    } catch (err) {
      setError(err instanceof ApiError ? err.userMessage : err instanceof Error ? err.message : "Check-out failed.");
    } finally {
      setBusy(false);
    }
  }

  if (!user?.employeeId) {
    return (
      <div className="mx-auto max-w-2xl p-8">
        <ErrorBanner message="This account has no employee profile, so it can't check in/out. Sign in as employee1, employee2, manager1, or hrmanager1." />
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-2xl p-8">
      <h1 className="mb-6 text-xl font-semibold text-gray-900">Today</h1>
      <ErrorBanner message={error} />

      <div className="mb-8 rounded-lg border border-gray-200 bg-white p-6">
        {current === undefined ? (
          <p className="text-sm text-gray-500">Loading...</p>
        ) : current ? (
          <div className="space-y-2 text-sm">
            <p>
              Checked in at <strong>{new Date(current.checkInAt!).toLocaleTimeString()}</strong> ({current.officeName}
              , {current.checkInDistanceMeters?.toFixed(0)}m from office)
            </p>
            <button
              onClick={handleCheckOut}
              disabled={busy}
              className="rounded bg-gray-900 px-4 py-2 text-sm font-medium text-white hover:bg-gray-800 disabled:opacity-50"
            >
              {busy ? "Working..." : "Check out"}
            </button>
          </div>
        ) : (
          <div className="space-y-2 text-sm">
            <p className="text-gray-600">You have not checked in today.</p>
            <button
              onClick={handleCheckIn}
              disabled={busy}
              className="rounded bg-gray-900 px-4 py-2 text-sm font-medium text-white hover:bg-gray-800 disabled:opacity-50"
            >
              {busy ? "Working..." : "Check in"}
            </button>
          </div>
        )}
      </div>

      <h2 className="mb-3 text-sm font-semibold text-gray-900">Last 7 days</h2>
      <div className="overflow-hidden rounded-lg border border-gray-200 bg-white">
        <table className="w-full text-sm">
          <thead className="bg-gray-50 text-left text-xs uppercase text-gray-500">
            <tr>
              <th className="px-4 py-2">Date</th>
              <th className="px-4 py-2">Check-in</th>
              <th className="px-4 py-2">Check-out</th>
              <th className="px-4 py-2">Worked</th>
              <th className="px-4 py-2">Status</th>
            </tr>
          </thead>
          <tbody>
            {recent.length === 0 ? (
              <tr>
                <td colSpan={5} className="px-4 py-4 text-center text-gray-500">
                  No records in the last 7 days.
                </td>
              </tr>
            ) : (
              recent.map((r) => (
                <tr key={r.id} className="border-t border-gray-100">
                  <td className="px-4 py-2">{r.workDate}</td>
                  <td className="px-4 py-2">{r.checkInAt ? new Date(r.checkInAt).toLocaleTimeString() : "-"}</td>
                  <td className="px-4 py-2">{r.checkOutAt ? new Date(r.checkOutAt).toLocaleTimeString() : "-"}</td>
                  <td className="px-4 py-2">{r.workedMinutes != null ? `${r.workedMinutes} min` : "-"}</td>
                  <td className="px-4 py-2">
                    <StatusBadge status={r.status} />
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export default function DashboardPage() {
  return (
    <RequireAuth>
      <DashboardContent />
    </RequireAuth>
  );
}
