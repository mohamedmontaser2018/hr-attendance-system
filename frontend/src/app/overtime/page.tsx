"use client";

import { FormEvent, useCallback, useEffect, useState } from "react";
import RequireAuth from "@/components/RequireAuth";
import ErrorBanner from "@/components/ErrorBanner";
import StatusBadge from "@/components/StatusBadge";
import { useAuth } from "@/hooks/useAuth";
import { ApiError } from "@/utils/apiError";
import { approveOvertime, listAllOvertime, overtimeForEmployee, rejectOvertime, requestOvertime } from "@/services/overtimeService";
import { OvertimeRequestResponse } from "@/types/api";

function OvertimeContent() {
  const { user, hasPermission } = useAuth();
  const [mine, setMine] = useState<OvertimeRequestResponse[]>([]);
  const [pending, setPending] = useState<OvertimeRequestResponse[]>([]);
  const [error, setError] = useState<string | null>(null);

  const [workDate, setWorkDate] = useState("");
  const [hours, setHours] = useState("");
  const [reason, setReason] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const canApprove = hasPermission("OVERTIME_APPROVE");

  const load = useCallback(async () => {
    setError(null);
    try {
      const loaders: Promise<unknown>[] = [];
      if (user?.employeeId) loaders.push(overtimeForEmployee(user.employeeId).then(setMine));
      if (canApprove) {
        loaders.push(listAllOvertime().then((all) => setPending(all.filter((o) => o.status === "PENDING"))));
      }
      await Promise.all(loaders);
    } catch (err) {
      setError(err instanceof ApiError ? err.userMessage : "Could not load overtime data.");
    }
  }, [user?.employeeId, canApprove]);

  useEffect(() => {
    load();
  }, [load]);

  async function handleRequest(e: FormEvent) {
    e.preventDefault();
    if (!user?.employeeId) return;
    setSubmitting(true);
    setError(null);
    try {
      await requestOvertime(user.employeeId, workDate, Number(hours), reason);
      setWorkDate("");
      setHours("");
      setReason("");
      await load();
    } catch (err) {
      setError(err instanceof ApiError ? err.userMessage : "Could not submit overtime request.");
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDecision(id: number, approve: boolean) {
    setError(null);
    try {
      if (approve) await approveOvertime(id);
      else await rejectOvertime(id);
      await load();
    } catch (err) {
      setError(err instanceof ApiError ? err.userMessage : "Could not record the decision.");
    }
  }

  return (
    <div className="mx-auto max-w-3xl p-8">
      <h1 className="mb-6 text-xl font-semibold text-gray-900">Overtime</h1>
      <ErrorBanner message={error} />

      {user?.employeeId && (
        <form onSubmit={handleRequest} className="mb-8 rounded-lg border border-gray-200 bg-white p-6">
          <h2 className="mb-4 text-sm font-semibold text-gray-900">Request overtime</h2>
          <div className="mb-3 grid grid-cols-2 gap-4">
            <div>
              <label className="mb-1 block text-sm font-medium text-gray-700">Work date</label>
              <input
                type="date"
                className="w-full rounded border border-gray-300 px-3 py-2 text-sm"
                value={workDate}
                onChange={(e) => setWorkDate(e.target.value)}
                required
              />
            </div>
            <div>
              <label className="mb-1 block text-sm font-medium text-gray-700">Hours</label>
              <input
                type="number"
                step="0.5"
                min="0.5"
                className="w-full rounded border border-gray-300 px-3 py-2 text-sm"
                value={hours}
                onChange={(e) => setHours(e.target.value)}
                required
              />
            </div>
          </div>
          <label className="mb-1 block text-sm font-medium text-gray-700">Reason (optional)</label>
          <textarea
            className="mb-4 w-full rounded border border-gray-300 px-3 py-2 text-sm"
            value={reason}
            onChange={(e) => setReason(e.target.value)}
            rows={2}
          />
          <button
            type="submit"
            disabled={submitting}
            className="rounded bg-gray-900 px-4 py-2 text-sm font-medium text-white hover:bg-gray-800 disabled:opacity-50"
          >
            {submitting ? "Submitting..." : "Submit request"}
          </button>
        </form>
      )}

      {canApprove && (
        <div className="mb-8">
          <h2 className="mb-3 text-sm font-semibold text-gray-900">Pending approvals</h2>
          <OvertimeTable requests={pending} onDecision={handleDecision} showEmployee />
        </div>
      )}

      <div>
        <h2 className="mb-3 text-sm font-semibold text-gray-900">My requests</h2>
        <OvertimeTable requests={mine} />
      </div>
    </div>
  );
}

function OvertimeTable({
  requests,
  onDecision,
  showEmployee,
}: {
  requests: OvertimeRequestResponse[];
  onDecision?: (id: number, approve: boolean) => void;
  showEmployee?: boolean;
}) {
  return (
    <div className="overflow-hidden rounded-lg border border-gray-200 bg-white">
      <table className="w-full text-sm">
        <thead className="bg-gray-50 text-left text-xs uppercase text-gray-500">
          <tr>
            {showEmployee && <th className="px-4 py-2">Employee</th>}
            <th className="px-4 py-2">Date</th>
            <th className="px-4 py-2">Hours</th>
            <th className="px-4 py-2">Status</th>
            {onDecision && <th className="px-4 py-2" />}
          </tr>
        </thead>
        <tbody>
          {requests.length === 0 ? (
            <tr>
              <td colSpan={5} className="px-4 py-4 text-center text-gray-500">
                Nothing here.
              </td>
            </tr>
          ) : (
            requests.map((r) => (
              <tr key={r.id} className="border-t border-gray-100">
                {showEmployee && <td className="px-4 py-2">{r.employeeName}</td>}
                <td className="px-4 py-2">{r.workDate}</td>
                <td className="px-4 py-2">{r.hours}</td>
                <td className="px-4 py-2">
                  <StatusBadge status={r.status} />
                </td>
                {onDecision && (
                  <td className="px-4 py-2 text-right space-x-3">
                    <button onClick={() => onDecision(r.id, true)} className="text-xs text-green-700 hover:underline">
                      Approve
                    </button>
                    <button onClick={() => onDecision(r.id, false)} className="text-xs text-red-600 hover:underline">
                      Reject
                    </button>
                  </td>
                )}
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  );
}

export default function OvertimePage() {
  return (
    <RequireAuth>
      <OvertimeContent />
    </RequireAuth>
  );
}
