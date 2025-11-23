import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { PatientService } from '../../services/patient-service';
import { Router } from '@angular/router';
import { CommonModule, DatePipe } from '@angular/common';
import { NotificationService } from '../../services/notification-service';
import { AppointmentService } from '../../services/appointment-services';
import { FormsModule } from '@angular/forms';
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
  id: number;
  message: string;
  readFlag: boolean;
  createdAt: string;
}

interface DashboardData {
  nextAppointment: AppointmentInfo | null;
  totalAppointments: number;
  assignedDoctor: DoctorInfo | null;
  notifications: NotificationInfo[];
  unreadCount: number;
}
@Component({
  selector: 'app-patient-dashboard',
  imports: [DatePipe, CommonModule, FormsModule],
  templateUrl: './patient-dashboard.html',
  styleUrl: './patient-dashboard.css'
})
export class PatientDashboard implements OnInit {
 user: any = {};
  data: DashboardData = {
    nextAppointment: null,
    totalAppointments: 0,
    assignedDoctor: null,
    notifications: [],
    unreadCount: 0
  };

  isLoading = true;
  errorMessage = '';

  // Appointment form data
  appointment = {
    doctorEmail: '',
    date: '',
    time: ''
  };
doctors: any[] = [];

  constructor(
    public authService: AuthService,
    public router: Router,
    private patientService: PatientService,
    private notificationService: NotificationService,
    private appointmentService: AppointmentService
  ) {}

  ngOnInit(): void {
    const loggedUser = this.authService.getLoggedInUser();
    if (!loggedUser) {
      this.router.navigate(['/login']);
      return;
    }

    this.user = loggedUser;
     this.loadDoctors();
    this.loadDashboardData();
    this.loadNotifications();

    // Auto-refresh notifications every 30 seconds
    setInterval(() => this.loadNotifications(), 30000);
  }
  loadDoctors() {
  this.appointmentService.getAllDoctors().subscribe({
    next: (res) => {
      console.log("Doctors Loaded:", res); // Check in browser console
      this.doctors = res;
    },
    error: (err) => console.error('Failed to load doctors', err)
  });
}

  // Load patient dashboard summary (appointments + doctor)
  loadDashboardData(): void {
    this.patientService.getDashboardSummary(this.user.email).subscribe({
      next: (res: DashboardData) => {
        console.log("Doctors Loaded:", res);
        this.data.nextAppointment = res.nextAppointment;
        this.data.totalAppointments = res.totalAppointments;
        this.data.assignedDoctor = res.assignedDoctor;
        this.isLoading = false;
      },
      error: (err) => {
        this.errorMessage = err.message || 'Failed to load dashboard data.';
        this.isLoading = false;
      }
    });
  }

  // Load notifications
  loadNotifications(): void {
    this.notificationService.getNotifications(this.user.email).subscribe({
      next: (res) => {
        this.data.notifications = res;
        this.data.unreadCount = res.filter((n) => !n.readFlag).length;
      },
      error: (err) => {
        console.error('Failed to load notifications', err);
      }
    });
  }

  // Mark single notification as read
  markNotificationAsRead(notification: NotificationInfo): void {
    if (!notification.readFlag) {
      this.notificationService.markAsRead(notification.id).subscribe({
        next: () => {
          notification.readFlag = true;
          this.data.unreadCount = this.data.notifications.filter(n => !n.readFlag).length;
        },
        error: (err) => console.error('Error marking notification as read:', err)
      });
    }
  }

  // Clear all notifications
  clearAllNotifications(): void {
    if (confirm('Are you sure you want to clear all notifications?')) {
      this.notificationService.clearAll(this.user.email).subscribe({
        next: () => {
          this.data.notifications = [];
          this.data.unreadCount = 0;
        },
        error: (err) => console.error('Error clearing notifications:', err)
      });
    }
  }

  //  Book new appointment (for patient)
  bookAppointment(): void {
    if (!this.appointment.doctorEmail || !this.appointment.date || !this.appointment.time) {
      alert('Please fill all fields before booking an appointment.');
      return;
      
    }

    const selectedDoctor = this.doctors.find(
      (d) => d.email === this.appointment.doctorEmail
    );

    const appointmentData = {
      patientName: this.user.name || 'Unknown Patient',
      patientEmail: this.user.email,
      doctorName: selectedDoctor?.name || '',
      doctorEmail: this.appointment.doctorEmail,
      date: this.appointment.date,
      time: this.appointment.time,
      status: 'PENDING',
      createdBy: 'PATIENT'
    };

    this.appointmentService.bookAppointment(appointmentData as any).subscribe({
      next: () => {
        alert('Appointment request sent successfully!');
        this.appointment = { doctorEmail: '', date: '', time: '' };
        this.loadDashboardData();
      },
      error: (err) => {
        console.error(' Error booking appointment:', err);
        alert('Failed to book appointment. Please try again later.');
      }
    });
  }
 // Logout
  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}