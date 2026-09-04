"use client";

import { FormEvent, useState } from "react";
import RequireAuth from "@/components/RequireAuth";
import ErrorBanner from "@/components/ErrorBanner";
import { ApiError } from "@/utils/apiError";
import { attendanceSummary, payrollExportCsv } from "@/services/reportingService";
import { AttendanceSummaryDto } from "@/types/api";

function defaultFrom() {
  const d = new Date();
  d.setDate(1);
  return d.toISOString().slice(0, 10);
}

function ReportsContent() {
  const [from, setFrom] = useState(defaultFrom());
  const [to, setTo] = useState(new Date().toISOString().slice(0, 10));
  const [rows, setRows] = useState<AttendanceSummaryDto[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function handleGenerate(e: FormEvent) {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      setRows(await attendanceSummary(from, to));
    } catch (err) {
      setError(err instanceof ApiError ? err.userMessage : "Could not load the attendance summary.");
    } finally {
      setLoading(false);
    }
  }

  async function handleExport() {
    setError(null);
    try {
      const csv = await payrollExportCsv(from, to);
      const blob = new Blob([csv], { type: "text/csv" });
      const url = URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      a.download = `payroll-export-${from}-to-${to}.csv`;
      document.body.appendChild(a);
      a.click();
      a.remove();
      URL.revokeObjectURL(url);
    } catch (err) {
      setError(err instanceof ApiError ? err.userMessage : "Could not export payroll data.");
    }
  }

  return (
    <div className="mx-auto max-w-3xl p-8">
      <h1 className="mb-6 text-xl font-semibold text-gray-900">Reports</h1>
      <ErrorBanner message={error} />

      <form onSubmit={handleGenerate} className="mb-6 flex items-end gap-4 rounded-lg border border-gray-200 bg-white p-6">
        <div>
          <label className="mb-1 block text-sm font-medium text-gray-700">From</label>
          <input
            type="date"
            className="rounded border border-gray-300 px-3 py-2 text-sm"
            value={from}
            onChange={(e) => setFrom(e.target.value)}
          />
        </div>
        <div>
          <label className="mb-1 block text-sm font-medium text-gray-700">To</label>
          <input
            type="date"
            className="rounded border border-gray-300 px-3 py-2 text-sm"
            value={to}
            onChange={(e) => setTo(e.target.value)}
          />
        </div>
        <button
          type="submit"
          disabled={loading}
          className="rounded bg-gray-900 px-4 py-2 text-sm font-medium text-white hover:bg-gray-800 disabled:opacity-50"
        >
          {loading ? "Loading..." : "Generate summary"}
        </button>
        <button
          type="button"
          onClick={handleExport}
          className="rounded border border-gray-300 px-4 py-2 text-sm font-medium text-gray-700 hover:bg-gray-50"
        >
          Export payroll CSV
        </button>
      </form>

      <div className="overflow-hidden rounded-lg border border-gray-200 bg-white">
        <table className="w-full text-sm">
          <thead className="bg-gray-50 text-left text-xs uppercase text-gray-500">
            <tr>
              <th className="px-4 py-2">Employee</th>
              <th className="px-4 py-2">Days present</th>
              <th className="px-4 py-2">Worked minutes</th>
              <th className="px-4 py-2">Approved leave days</th>
            </tr>
          </thead>
          <tbody>
            {rows.length === 0 ? (
              <tr>
                <td colSpan={4} className="px-4 py-4 text-center text-gray-500">
                  Generate a summary to see results.
                </td>
              </tr>
            ) : (
              rows.map((r) => (
                <tr key={r.employeeId} className="border-t border-gray-100">
                  <td className="px-4 py-2">{r.employeeName}</td>
                  <td className="px-4 py-2">{r.daysPresent}</td>
                  <td className="px-4 py-2">{r.totalWorkedMinutes}</td>
                  <td className="px-4 py-2">{r.approvedLeaveDays}</td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export default function ReportsPage() {
  return (
    <RequireAuth>
      <ReportsContent />
    </RequireAuth>
  );
}
