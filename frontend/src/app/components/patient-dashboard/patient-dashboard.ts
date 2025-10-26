import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { PatientService } from '../../services/patient-service';
import { Router, RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
interface AppointmentInfo {
  doctorName: string;
  date: string;
  time: string;
}

interface DoctorInfo {
  name: string;
  specialization: string;
}

interface NotificationInfo {
  message: string;
}

interface DashboardData {
  nextAppointment: AppointmentInfo | null;
  totalAppointments: number;
  assignedDoctor: DoctorInfo | null;
  notifications: NotificationInfo[];
}
@Component({
  selector: 'app-patient-dashboard',
  imports: [DatePipe, RouterLink],
  templateUrl: './patient-dashboard.html',
  styleUrl: './patient-dashboard.css'
})
export class PatientDashboard  implements OnInit{
 user: any = {};
  data: DashboardData = {
    nextAppointment: null,
    totalAppointments: 0,
    assignedDoctor: null,
    notifications: [],
  };
  isLoading = true;
  errorMessage = '';

  constructor(
    public authService: AuthService,
    public router: Router,
    private patientService: PatientService
  ) {}

  ngOnInit(): void {
    const loggedUser = this.authService.getLoggedInUser();
    if (!loggedUser) {
      this.router.navigate(['/login']);
      return;
    }

    this.user = loggedUser;
    this.loadDashboardData();
  }

  loadDashboardData(): void {
    this.patientService.getDashboardSummary(this.user.email).subscribe({
      next: (res: DashboardData) => {
        this.data = res;
        this.isLoading = false;
      },
      error: (err) => {
        this.errorMessage = err.message || 'Failed to load data.';
        this.isLoading = false;
      },
    });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

   
}