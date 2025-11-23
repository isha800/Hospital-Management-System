import { CommonModule } from '@angular/common';
import { Component, ViewEncapsulation } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule,FormsModule,RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css',
   encapsulation: ViewEncapsulation.None 
})
export class Login {
  
  showLogin = true;
  isLoading = false;
  errorMessage = '';

 
  loginEmail = '';
  loginPassword = '';

 
  registerName = '';
  registerEmail = '';
  registerPassword = '';
  registerRole = '';

  constructor(private authService: AuthService, private router: Router) {}

 
 login(): void {
  if (!this.loginEmail || !this.loginPassword) {
    this.errorMessage = 'Please enter both email and password.';
    return;
  }

  this.isLoading = true;
  this.errorMessage = '';

  const credentials = {
    email: this.loginEmail.trim(),
    password: this.loginPassword.trim(),
  };

  this.authService.login(credentials).subscribe({
    next: (res: any) => {
       console.log('Login response:', res);
      this.isLoading = false;

      //  Extract data safely
      const user = this.authService.getLoggedInUser() || res;

      // Save doctor details in localStorage
      if (user.role && user.role.toUpperCase() === 'DOCTOR') {
        localStorage.setItem('doctorDetails', JSON.stringify(user));
      }

      alert(`Welcome back, ${user?.name || 'User'}!`);

      const role = (user?.role || '').toUpperCase();

      //  Role-based routing
      if (role === 'ADMIN') {
        this.router.navigate(['/dashboard']);
      } else if (role === 'DOCTOR') {
        this.router.navigate(['/doctor-dashboard']);
      } else if (role === 'PATIENT') {
        this.router.navigate(['/patient-dashboard']);
      } else {
        this.router.navigate(['/dashboard']);
      }
    },
    error: (err) => {
      this.isLoading = false;
      this.errorMessage = err.message || 'Login failed. Please try again.';
      alert(this.errorMessage);
    },
  });
}

  /**  REGISTER (Doctor / Patient Only) */
  register(): void {
    if (!this.registerName || !this.registerEmail || !this.registerPassword || !this.registerRole) {
      this.errorMessage = 'Please fill all fields.';
      return;
    }

    if (this.registerRole.toUpperCase() === 'ADMIN') {
      alert(' Admin cannot self-register.');
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';

    const newUser = {
      name: this.registerName.trim(),
      email: this.registerEmail.trim(),
      password: this.registerPassword.trim(),
      role: this.registerRole.trim().toUpperCase(),
    };

    this.authService.register(newUser).subscribe({
      next: () => {
        this.isLoading = false;
        alert(' Registration successful! Please log in now.');
        this.showLogin = true;
        this.clearFields();
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = err.message || 'Registration failed.';
        alert(this.errorMessage);
      },
    });
  }

  /**  CLEAR FORM FIELDS */
  clearFields(): void {
    this.registerName = '';
    this.registerEmail = '';
    this.registerPassword = '';
    this.registerRole = '';
    this.loginEmail = '';
    this.loginPassword = '';
  }

  /**  TOGGLE BETWEEN LOGIN / REGISTER */
  toggleForm(): void {
    this.showLogin = !this.showLogin;
    this.errorMessage = '';
    this.clearFields();
  }
  
 showPassword: boolean = false;

togglePasswordVisibility() {
  this.showPassword = !this.showPassword;
}
}