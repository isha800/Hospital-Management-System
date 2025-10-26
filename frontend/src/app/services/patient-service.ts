import { HttpClient} from '@angular/common/http';
import { Injectable } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { Observable } from 'rxjs/internal/Observable';

 export interface PatientInfo {
  id?: number;
  name: string;
  email?: string;
  phone?: string;
  gender?: string;
  address?: string;
  age?: number;
  doctorId?: number;
}

@Injectable({
  providedIn: 'root'
})
export class PatientService {
 private apiUrl = 'http://localhost:8080/api/patients';
  private patientDashboardUrl = 'http://localhost:8080/api/patient'; // for patient self-data

  constructor(private http: HttpClient) {}

  // ================== 🩺 ADMIN FUNCTIONS ==================

  /** ✅ Get all patients (for Admin dashboard) */
  getPatients(): Observable<PatientInfo[]> {
    return this.http
      .get<PatientInfo[]>(this.apiUrl)
      .pipe(catchError(this.handleError));
  }

  /** ✅ Add new patient (admin only) */
  addPatient(patient: PatientInfo): Observable<PatientInfo> {
    return this.http
      .post<PatientInfo>(this.apiUrl, patient)
      .pipe(catchError(this.handleError));
  }

  /** ✅ Update patient record (admin only) */
  updatePatient(id: number, patient: PatientInfo): Observable<PatientInfo> {
    return this.http
      .put<PatientInfo>(`${this.apiUrl}/${id}`, patient)
      .pipe(catchError(this.handleError));
  }

  /** ✅ Delete a patient (admin only) */
  deletePatient(id: number): Observable<void> {
    return this.http
      .delete<void>(`${this.apiUrl}/${id}`)
      .pipe(catchError(this.handleError));
  }

  // ================== 🧠 PATIENT DASHBOARD FUNCTIONS ==================

  /**
   * ✅ Get dashboard summary for logged-in patient
   * Includes next appointment, total appointments, assigned doctor, notifications
   */
  getDashboardSummary(email: string): Observable<any> {
    return this.http
      .get<any>(`${this.patientDashboardUrl}/summary/${email}`)
      .pipe(catchError(this.handleError));
  }

  // ================== ⚠️ CENTRALIZED ERROR HANDLER ==================
  private handleError(error: any) {
    console.error('🚨 PatientService Error:', error);
    return throwError(() => new Error('Something went wrong. Please try again.'));
  }
}