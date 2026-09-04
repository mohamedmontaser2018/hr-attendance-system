"use client";

import { FormEvent, useCallback, useEffect, useState } from "react";
import RequireAuth from "@/components/RequireAuth";
import ErrorBanner from "@/components/ErrorBanner";
import StatusBadge from "@/components/StatusBadge";
import { useAuth } from "@/hooks/useAuth";
import { ApiError } from "@/utils/apiError";
import {
  approveLeave,
  cancelLeave,
  leaveForEmployee,
  listLeaveTypes,
  rejectLeave,
  requestLeave,
  searchLeave,
} from "@/services/leaveService";
import { LeaveRequestResponse, LeaveTypeResponse } from "@/types/api";

function LeaveContent() {
  const { user, hasPermission } = useAuth();
  const [types, setTypes] = useState<LeaveTypeResponse[]>([]);
  const [mine, setMine] = useState<LeaveRequestResponse[]>([]);
  const [pending, setPending] = useState<LeaveRequestResponse[]>([]);
  const [error, setError] = useState<string | null>(null);

  const [leaveTypeId, setLeaveTypeId] = useState<number | "">("");
  const [startDate, setStartDate] = useState("");
  const [endDate, setEndDate] = useState("");
  const [reason, setReason] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const canApprove = hasPermission("LEAVE_APPROVE");

  const load = useCallback(async () => {
    setError(null);
    try {
      const loaders: Promise<unknown>[] = [listLeaveTypes().then(setTypes)];
      if (user?.employeeId) loaders.push(leaveForEmployee(user.employeeId).then(setMine));
      if (canApprove) loaders.push(searchLeave("PENDING").then(setPending));
      await Promise.all(loaders);
    } catch (err) {
      setError(err instanceof ApiError ? err.userMessage : "Could not load leave data.");
    }
  }, [user?.employeeId, canApprove]);

  useEffect(() => {
    load();
  }, [load]);

  async function handleRequest(e: FormEvent) {
    e.preventDefault();
    if (!user?.employeeId || leaveTypeId === "") return;
    setSubmitting(true);
    setError(null);
    try {
      await requestLeave(user.employeeId, leaveTypeId, startDate, endDate, reason);
      setStartDate("");
      setEndDate("");
      setReason("");
      setLeaveTypeId("");
      await load();
    } catch (err) {
      setError(err instanceof ApiError ? err.userMessage : "Could not submit leave request.");
    } finally {
      setSubmitting(false);
    }
  }

  async function handleCancel(id: number) {
    setError(null);
    try {
      await cancelLeave(id);
      await load();
    } catch (err) {
      setError(err instanceof ApiError ? err.userMessage : "Could not cancel request.");
    }
  }

  async function handleDecision(id: number, approve: boolean) {
    setError(null);
    try {
      if (approve) await approveLeave(id);
      else await rejectLeave(id);
      await load();
    } catch (err) {
      setError(err instanceof ApiError ? err.userMessage : "Could not record the decision.");
    }
  }

  return (
    <div className="mx-auto max-w-3xl p-8">
      <h1 className="mb-6 text-xl font-semibold text-gray-900">Leave</h1>
      <ErrorBanner message={error} />

      {user?.employeeId && (
        <form onSubmit={handleRequest} className="mb-8 rounded-lg border border-gray-200 bg-white p-6">
          <h2 className="mb-4 text-sm font-semibold text-gray-900">Request leave</h2>
          <div className="mb-3 grid grid-cols-2 gap-4">
            <div>
              <label className="mb-1 block text-sm font-medium text-gray-700">Leave type</label>
              <select
                className="w-full rounded border border-gray-300 px-3 py-2 text-sm"
                value={leaveTypeId}
                onChange={(e) => setLeaveTypeId(e.target.value ? Number(e.target.value) : "")}
                required
              >
                <option value="">Select...</option>
                {types.map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.name} {t.paid ? "(paid)" : "(unpaid)"}
                  </option>
                ))}
              </select>
            </div>
            <div />
            <div>
              <label className="mb-1 block text-sm font-medium text-gray-700">Start date</label>
              <input
                type="date"
                className="w-full rounded border border-gray-300 px-3 py-2 text-sm"
                value={startDate}
                onChange={(e) => setStartDate(e.target.value)}
                required
              />
            </div>
            <div>
              <label className="mb-1 block text-sm font-medium text-gray-700">End date</label>
              <input
                type="date"
                className="w-full rounded border border-gray-300 px-3 py-2 text-sm"
                value={endDate}
                onChange={(e) => setEndDate(e.target.value)}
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
          <RequestTable requests={pending} onDecision={handleDecision} showEmployee />
        </div>
      )}

      <div>
        <h2 className="mb-3 text-sm font-semibold text-gray-900">My requests</h2>
        <RequestTable requests={mine} onCancel={handleCancel} />
      </div>
    </div>
  );
}

function RequestTable({
  requests,
  onCancel,
  onDecision,
  showEmployee,
}: {
  requests: LeaveRequestResponse[];
  onCancel?: (id: number) => void;
  onDecision?: (id: number, approve: boolean) => void;
  showEmployee?: boolean;
}) {
  return (
    <div className="overflow-hidden rounded-lg border border-gray-200 bg-white">
      <table className="w-full text-sm">
        <thead className="bg-gray-50 text-left text-xs uppercase text-gray-500">
          <tr>
            {showEmployee && <th className="px-4 py-2">Employee</th>}
            <th className="px-4 py-2">Type</th>
            <th className="px-4 py-2">Dates</th>
            <th className="px-4 py-2">Days</th>
            <th className="px-4 py-2">Status</th>
            {(onCancel || onDecision) && <th className="px-4 py-2" />}
          </tr>
        </thead>
        <tbody>
          {requests.length === 0 ? (
            <tr>
              <td colSpan={6} className="px-4 py-4 text-center text-gray-500">
                Nothing here.
              </td>
            </tr>
          ) : (
            requests.map((r) => (
              <tr key={r.id} className="border-t border-gray-100">
                {showEmployee && <td className="px-4 py-2">{r.employeeName}</td>}
                <td className="px-4 py-2">{r.leaveTypeName}</td>
                <td className="px-4 py-2">
                  {r.startDate} → {r.endDate}
                </td>
                <td className="px-4 py-2">{r.durationDays}</td>
                <td className="px-4 py-2">
                  <StatusBadge status={r.status} />
                </td>
                {onCancel && r.status === "PENDING" && (
                  <td className="px-4 py-2 text-right">
                    <button onClick={() => onCancel(r.id)} className="text-xs text-red-600 hover:underline">
                      Cancel
                    </button>
                  </td>
                )}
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

export default function LeavePage() {
  return (
    <RequireAuth>
      <LeaveContent />
    </RequireAuth>
  );
}
