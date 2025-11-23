import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class NotificationService {
 private baseUrl = 'http://localhost:8080/api/notifications';

  constructor(private http: HttpClient) {}

  //  Get all notifications for a patient
  getNotifications(email: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/${email}`);
  }
  sendNotification(notification: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/send`, notification);
  }

  // Get only unread notifications (optional)
  getUnreadNotifications(email: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/${email}/unread`);
  }

  //  Mark a single notification as read
  markAsRead(id: number): Observable<string> {
    return this.http.put(`${this.baseUrl}/mark-read/${id}`, {}, { responseType: 'text' });
  }

  //  Clear all notifications for a patient
  clearAll(email: string): Observable<string> {
    return this.http.delete(`${this.baseUrl}/clear/${email}`, { responseType: 'text' });
  }
}