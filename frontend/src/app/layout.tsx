import type { Metadata } from "next";
import "./globals.css";
import { AuthProvider } from "@/auth/AuthContext";
import NavBar from "@/components/NavBar";

export const metadata: Metadata = {
  title: "HR Attendance",
  description: "Geofenced check-in/out, leave, and overtime workflows",
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="en">
      <body className="antialiased bg-gray-50 min-h-screen">
        <AuthProvider>
          <NavBar />
          {children}
        </AuthProvider>
      </body>
    </html>
  );
}
