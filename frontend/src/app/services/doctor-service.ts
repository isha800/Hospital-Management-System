import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
export interface doc {
  id?: number;
  name: string;
  specialization: string;
  contact: string;
  email: string;
  user?: { email: string }; //  added to match backend requirement
}

@Injectable({
  providedIn: 'root'
})
export class DoctorService {
  private baseUrl = 'http://localhost:8080/api/doctors';

  constructor(private http: HttpClient) {}

  //  Get all doctors
  getDoctors(): Observable<doc[]> {
    return this.http.get<doc[]>(this.baseUrl);
  }

  //  Add new doctor (attach user info automatically)
  addDoctor(doctor: doc): Observable<doc> {
    const payload = {
      ...doctor,
      user: { email: doctor.email } //  required by backend
    };
    return this.http.post<doc>(this.baseUrl, payload);
  }

  //  Update existing doctor
  updateDoctor(id: number, doctor: doc): Observable<doc> {
    const payload = {
      ...doctor,
      user: { email: doctor.email } //  include user info again
    };
    return this.http.put<doc>(`${this.baseUrl}/${id}`, payload);
  }

  //  Delete doctor by ID
  deleteDoctor(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  //  (Optional) Get doctor by ID
  getDoctorById(id: number): Observable<doc> {
    return this.http.get<doc>(`${this.baseUrl}/${id}`);
  }
}
