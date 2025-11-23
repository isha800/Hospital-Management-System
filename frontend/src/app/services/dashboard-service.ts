import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { catchError, map, Observable, throwError } from 'rxjs';
export interface Appointment {
  patientName: string;
  doctorName: string;
  date: string;
  time: string;
}

/** Dashboard Counts Model */
export interface DashboardCounts {
  doctors: number;
  patients: number;
  appointments: number;
  donors: number;
}

/** ⚙️ Custom Notification Model */
export interface AppNotification {
  id?: number;
  message: string;
  date: string;
  targetRole?: string;
  read?: boolean;
}
@Injectable({
  providedIn: 'root'
})
export class DashboardService {
  // ✅ Updated: Removed extra "/" from base URL
  private readonly baseUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  // ===================== DASHBOARD COUNTS =====================

  /** ✅ Get all counts (Doctors, Patients, Appointments, Donors) */
  getCounts(): Observable<DashboardCounts> {
    return this.http.get<DashboardCounts>(`${this.baseUrl}/dashboard/counts`).pipe(
      map((res) => ({
        doctors: res.doctors ?? 0,
        patients: res.patients ?? 0,
        appointments: res.appointments ?? 0,
        donors: res.donors ?? 0,
      })),
      catchError(this.handleError)
    );
  }

  /** 🧑‍⚕️ Get Doctor Count */
  getDoctorCount(): Observable<number> {
    return this.http
      .get<number>(`${this.baseUrl}/dashboard/doctors/count`)
      .pipe(catchError(this.handleError));
  }

  /** 👩‍🦰 Get Patient Count */
  getPatientCount(): Observable<number> {
    return this.http
      .get<number>(`${this.baseUrl}/dashboard/patients/count`)
      .pipe(catchError(this.handleError));
  }

  /** 📅 Get Appointment Count */
  getAppointmentCount(): Observable<number> {
    return this.http
      .get<number>(`${this.baseUrl}/dashboard/appointments/count`)
      .pipe(catchError(this.handleError));
  }

  /** 🩸 Get Donor Count */
  getDonorCount(): Observable<number> {
    return this.http
      .get<number>(`${this.baseUrl}/dashboard/donors/count`)
      .pipe(catchError(this.handleError));
  }

  // ===================== DATA LISTS =====================

  /** 📋 Get Upcoming Appointments */
  getUpcomingAppointments(): Observable<Appointment[]> {
    return this.http
      .get<Appointment[]>(`${this.baseUrl}/dashboard/upcoming`)
      .pipe(catchError(this.handleError));
  }

  /** 🔔 Get Notifications */
  getNotifications(): Observable<AppNotification[]> {
    return this.http
      .get<AppNotification[]>(`${this.baseUrl}/dashboard/notifications`)
      .pipe(
        map((res) =>
          res.map((n) => ({
            ...n,
            message: n.message || 'No message',
            read: n.read ?? false,
          }))
        ),
        catchError(this.handleError)
      );
  }

  // ===================== ANALYTICS =====================

  /** 📊 Get Analytics Data for Charts */
  getAnalytics(): Observable<any> {
    return this.http
      .get<any>(`${this.baseUrl}/analytics`)
      .pipe(catchError(this.handleError));
  }
  // ===================== AI FORECAST =====================

  /** 🤖 Get AI Appointment Forecast */
  getForecast(): Observable<any> {
    return this.http
      .get<any>(`${this.baseUrl}/ai/forecast`)
      .pipe(catchError(this.handleError));
  }

  // ===================== ERROR HANDLER =====================

  /** ⚠️ Centralized Error Handling */
  private handleError(error: any) {
    console.error('❌ DashboardService Error:', error);

    const errorMsg =
      error.error?.message ||
      error.message ||
      'Something went wrong! Please try again later.';

    return throwError(() => new Error(errorMsg));
  }
}
