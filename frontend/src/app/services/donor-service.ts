import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { catchError, Observable, throwError } from 'rxjs';
import { Donor } from '../models/donor.model';

@Injectable({
  providedIn: 'root'
})
export class DonorService {
  private baseUrl = 'http://localhost:8080/api/admin/donors';

  constructor(private http: HttpClient) {}

  /**
   * ✅ Create new donor
   */
  createDonor(donor: Donor): Observable<Donor> {
    return this.http.post<Donor>(this.baseUrl, donor).pipe(
      catchError(this.handleError<Donor>('createDonor'))
    );
  }

  /**
   * ✅ Get all donors (or by group if specified)
   */
  getDonors(group?: string): Observable<Donor[]> {
    let params = new HttpParams();
    if (group) params = params.set('group', group);

    return this.http.get<Donor[]>(this.baseUrl, { params }).pipe(
      catchError(this.handleError<Donor[]>('getDonors', []))
    );
  }

  /**
   * ✅ Delete donor by ID
   */
  deleteDonor(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`).pipe(
      catchError(this.handleError<void>('deleteDonor'))
    );
  }

  /**
   * ✅ Search donors by name or city (frontend filter alternative)
   *    - This method can be used later if backend supports search.
   */
  searchDonors(query: string): Observable<Donor[]> {
    const params = new HttpParams().set('q', query);
    return this.http.get<Donor[]>(`${this.baseUrl}/search`, { params }).pipe(
      catchError(this.handleError<Donor[]>('searchDonors', []))
    );
  }

  
  /**
   * ⚠️ Centralized error handling
   */
  private handleError<T>(operation = 'operation', result?: T) {
    return (error: any): Observable<T> => {
      console.error(`❌ ${operation} failed:`, error);
      return throwError(() => new Error(error.message || 'Server error'));
    };
  }
}