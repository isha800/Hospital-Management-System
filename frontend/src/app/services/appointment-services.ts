
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
export interface Appoint {
  id?: number;
  patientName?: string;
  patientEmail?: string;
  doctorName?: string;
  doctorEmail?: string;
  date: string;
  time: string;
  status?: string;
  createdBy?: string; // NEW: identifies who created (ADMIN / PATIENT)
}

@Injectable({
  providedIn: 'root'
})
export class AppointmentService {
  
  // 🌍 Backend URLs
  private baseUrl = 'http://localhost:8080/api/appointments';
  private doctorUrl = 'http://localhost:8080/api/doctors/names';
  private patientUrl = 'http://localhost:8080/api/patients/names';


  private jsonHeaders = { headers: new HttpHeaders({ 'Content-Type': 'application/json' }) };

  constructor(private http: HttpClient) {}

  // ---------------------------
  // Basic CRUD
  // ---------------------------

  /** 🔹 Get all appointments (Admin view: includes both Admin + Patient created) */
  getAppointments(): Observable<Appoint[]> {
    return this.http.get<Appoint[]>(this.baseUrl);
  }

  /** 🔹 Add new appointment (used by Admin directly) */
  addAppointment(appointment: Appoint): Observable<Appoint> {
    return this.http.post<Appoint>(this.baseUrl + '/admin/add', appointment, this.jsonHeaders);
  }

  /** 🔹 Update an existing appointment */
  updateAppointment(id: number, appointment: Appoint): Observable<Appoint> {
    return this.http.put<Appoint>(`${this.baseUrl}/${id}`, appointment, this.jsonHeaders);
  }

  /** 🔹 Delete an appointment (Admin only) */
  deleteAppointment(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  // ---------------------------
  // Dropdown data
  // ---------------------------
  getAllDoctors(): Observable<any[]> {
    return this.http.get<any[]>(this.doctorUrl);
  }

  getAllPatients(): Observable<any[]> {
    return this.http.get<any[]>(this.patientUrl);
  }

  // ---------------------------
  //  Admin actions: Approve / Decline
  // ---------------------------

  /**
   * Approve an appointment (Admin action)
   * @param id Appointment ID
   * @param payload { appointmentDate, appointmentTime, doctorId }
   */
  approveAppointment(
    id: number,
    payload: { appointmentDate: string; appointmentTime: string; doctorId: number | string }
  ): Observable<any> {
    return this.http.put<any>(`${this.baseUrl}/${id}/approve`, payload, this.jsonHeaders);
  }

  /**
   * Decline an appointment (Admin action)
   * @param id Appointment ID
   * @param data { reason: string }
   */
  declineAppointment(id: number, data: { reason: string }): Observable<any> {
    return this.http.put<any>(`${this.baseUrl}/${id}/decline`, data, this.jsonHeaders);
  }

  // ---------------------------
  // Patient Booking API
  // ---------------------------

  /**
   *  Patient books a new appointment
   * @param payload { patientEmail, doctorEmail, date, time, status }
   */
  bookAppointment(payload: {
    patientEmail: string;
    doctorEmail: string;
    date: string;
    time: string;
    status: string;
  }): Observable<Appoint> {
    return this.http.post<Appoint>(this.baseUrl, payload, this.jsonHeaders);
  }
  // ---------------------------
  //  Patient dashboard helpers
  // ---------------------------

  /** Get upcoming appointment for a patient */
  getUpcomingAppointment(email: string): Observable<Appoint | null> {
    return this.http.get<Appoint | null>(`${this.baseUrl}/upcoming/${encodeURIComponent(email)}`);
  }

  /** Get total appointment count for a patient */
  getAppointmentCount(email: string): Observable<number> {
    return this.http.get<number>(`${this.baseUrl}/count/${encodeURIComponent(email)}`);
  }
  // ---------------------------
  // Optional helper: Pending Appointments (for Admin pagination)
  // ---------------------------
  getPendingAppointments(page = 0, size = 20): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}/pending?page=${page}&size=${size}`);
  }
  // ✅ Mark appointment as completed (Fixed)
  markAsCompleted(id: number): Observable<any> {
    return this.http.put(`${this.baseUrl}/${id}/complete`, {});
  }

}