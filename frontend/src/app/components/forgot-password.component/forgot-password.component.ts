import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-forgot-password.component',
  imports: [FormsModule,CommonModule,RouterLink],
  templateUrl: './forgot-password.component.html',
  styleUrl: './forgot-password.component.css'
})
export class ForgotPasswordComponent {
 email: string = '';
message: string = '';
errorMessage: string = '';

constructor(private authService: AuthService) {}

sendResetLink() {
  this.message = '';
  this.errorMessage = '';

  // ✅ Correct method name (matches AuthService)
  this.authService.forgotPassword(this.email).subscribe({
    next: (res: any) => {
      this.message = res?.message || '✅ Reset link sent to your email.';
    },
    error: (err: any) => { // ✅ Explicit type for Angular strict mode
      console.error('❌ Forgot Password Error:', err);
      this.errorMessage = err.error?.message || 'Failed to send reset link.';
    },
  });
}
}
