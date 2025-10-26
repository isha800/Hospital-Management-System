import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { catchError, Observable, tap, throwError } from 'rxjs';
 export interface LoginResponse {
  token: string;
  name?: string;
  email?: string;
  role?: string;
  user?: {
    id?: number;
    name?: string;
    email?: string;
    role?: string;
  };
}

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  // ✅ Direct backend URL (no environment dependency)
  private readonly baseUrl = 'http://localhost:8080/api/auth';

  constructor(private http: HttpClient) {}

  /** 🔐 LOGIN */
  login(data: { email: string; password: string }): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.baseUrl}/login`, data).pipe(
      tap((res) => {
        if (res?.token) {
          // ✅ Normalize user info (supports both flat and nested structures)
          const userInfo = {
            name: res.user?.name ?? res.name ?? 'Unknown',
            email: res.user?.email ?? res.email ?? '',
            role: res.user?.role ?? res.role ?? 'USER',
            token: res.token,
          };

          localStorage.setItem('authToken', userInfo.token);
          localStorage.setItem('user', JSON.stringify(userInfo));

          console.log('✅ User saved to localStorage:', userInfo);
        } else {
          console.warn('⚠️ Invalid login response from server:', res);
        }
      }),
      catchError(this.handleError)
    );
  }

  /** 🩺 REGISTER (Doctor / Patient only) */
  register(data: {
    name: string;
    email: string;
    password: string;
    role: string;
  }): Observable<any> {
    return this.http
      .post(`${this.baseUrl}/register`, data)
      .pipe(catchError(this.handleError));
  }

  /** ❓ FORGOT PASSWORD (Send Reset Link) */
  forgotPassword(email: string): Observable<any> {
    return this.http
      .post(`${this.baseUrl}/forgot-password`, { email })
      .pipe(catchError(this.handleError));
  }

  /** 🔄 RESET PASSWORD */
  resetPassword(token: string, newPassword: string): Observable<any> {
    return this.http
      .post(`${this.baseUrl}/reset-password`, { token, newPassword })
      .pipe(catchError(this.handleError));
  }

  /** 🚪 LOGOUT */
  logout(): void {
    localStorage.removeItem('authToken');
    localStorage.removeItem('user');
  }

  /** 👤 GET LOGGED-IN USER (Safe Parse) */
  getLoggedInUser(): any {
    try {
      const storedUser = localStorage.getItem('user');
      if (!storedUser) return null;
      return JSON.parse(storedUser);
    } catch (error) {
      console.error('❌ Error parsing stored user:', error);
      return null;
    }
  }

  /** 🧠 CHECK IF USER IS LOGGED IN */
  isLoggedIn(): boolean {
    return !!localStorage.getItem('authToken');
  }

  /** 🧾 GET TOKEN (for interceptors or manual use) */
  getToken(): string | null {
    return localStorage.getItem('authToken');
  }

  /** ⚠️ CENTRALIZED ERROR HANDLER */
  private handleError(error: HttpErrorResponse) {
    let message = 'Something went wrong. Please try again later.';

    if (error.status === 0) {
      message = '🚫 Cannot connect to backend. Please check your server.';
    } else if (error.status === 400) {
      message = 'Bad request. Please check your input.';
    } else if (error.status === 401) {
      message = 'Invalid email or password.';
    } else if (error.status === 403) {
      message = 'Access denied.';
    } else if (error.status === 404) {
      message = 'Requested resource not found.';
    } else if (error.status === 409) {
      message = 'Email already registered.';
    } else if (error.error?.message) {
      message = error.error.message;
    }

    console.error('🚨 AuthService Error:', error);
    return throwError(() => new Error(message));
  }
}