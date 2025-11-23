import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class DoctorDashboardService {
 private doctorBaseUrl = 'http://localhost:8080/api/doctor';
  private appointmentBaseUrl = 'http://localhost:8080/api/appointments';
  private aiBaseUrl = 'http://localhost:8080/api/ai';
  

  constructor(private http: HttpClient) {}

  //  Fetch dashboard statistics
  getDoctorStats(email: string): Observable<any> {
    return this.http.get(`${this.doctorBaseUrl}/dashboard/${email}`);
  }

  //  Fetch next (upcoming) appointment for a doctor
  getNextAppointment(email: string): Observable<any> {
    return this.http.get(`${this.appointmentBaseUrl}/next-appointment/${email}`);
  }

  // AI-based appointment prediction (trend analysis)
  getAppointmentPrediction(email: string): Observable<any> {
    return this.http.get(`${this.aiBaseUrl}/predictAppointments/${email}`);
  }
  getDoctorAnalytics(email: string): Observable<any> {
  return this.http.get(`${this.doctorBaseUrl}/analytics?email=${email}`);
}

getAIForecast(email: string): Observable<any> {
  return this.http.get(`${this.doctorBaseUrl}/forecast?email=${email}`);
}
}