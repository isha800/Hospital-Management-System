import { HttpClient} from '@angular/common/http';
import { Injectable } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { Observable } from 'rxjs/internal/Observable';

export interface PatientInfo {
  id?: number;
  name: string;
  email: string;
  contact?: string;
  gender?: string;
  address?: string;
  age?: number;
  doctorId?: number;
  userId?: number;
}

@Injectable({
  providedIn: 'root'
})
export class PatientService {
 private apiUrl = 'http://localhost:8080/api/patients';
  private patientDashboardUrl = 'http://localhost:8080/api/patient'; 

  constructor(private http: HttpClient) {}
  getPatients(): Observable<PatientInfo[]> {
    return this.http
      .get<PatientInfo[]>(this.apiUrl)
      .pipe(catchError(this.handleError));
  }

 
  addPatient(patient: PatientInfo): Observable<PatientInfo> {
    return this.http
      .post<PatientInfo>(this.apiUrl, patient)
      .pipe(catchError(this.handleError));
  }


  updatePatient(id: number, patient: PatientInfo): Observable<PatientInfo> {
  console.log('Patient data before update:', patient);
  return this.http
    .put<PatientInfo>(`${this.apiUrl}/${id}`, patient)
    .pipe(catchError(this.handleError));
}


  deletePatient(id: number): Observable<string> {
  return this.http
    .delete(`${this.apiUrl}/${id}`, { responseType: 'text' })
    .pipe(catchError(this.handleError));
}

 
  getDashboardSummary(email: string): Observable<any> {
    return this.http
      .get<any>(`${this.patientDashboardUrl}/summary/${email}`)
      .pipe(catchError(this.handleError));
  }

 
  private handleError(error: any) {
    console.error(' PatientService Error:', error);
    return throwError(() => new Error('Something went wrong. Please try again.'));
  }
}