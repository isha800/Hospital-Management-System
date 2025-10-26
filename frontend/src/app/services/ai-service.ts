import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { catchError, Observable, throwError } from 'rxjs';
export interface AiResponse {
  conditions: string[];
  medicines: string[];
  visitAdvice: string;
  riskLevel: string;
  suggestedDoctor: string;
  advice: string;
}

@Injectable({
  providedIn: 'root'
})
export class AiService {
 private baseUrl = 'http://localhost:8080/api/ai'; // ✅ Your backend base endpoint

  constructor(private http: HttpClient) {}

  /**
   * 🧠 Send symptoms text to backend AI analyzer
   * @param symptoms user-entered or voice-detected symptoms
   */
  analyzeSymptoms(symptoms: string): Observable<AiResponse> {
    return this.http
      .post<AiResponse>(`${this.baseUrl}/analyze-symptoms`, { symptoms })
      .pipe(catchError(this.handleError));
  }

  /**
   * ⚠️ Centralized error handler
   */
  private handleError(error: any) {
    console.error('🚨 AI Service Error:', error);
    const message =
      error?.error?.message || 'Something went wrong while analyzing symptoms.';
    return throwError(() => new Error(message));
  }
}