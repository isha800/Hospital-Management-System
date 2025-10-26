import { Component, OnInit } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { AppNotification, Appointment, DashboardService } from '../../services/dashboard-service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ChartData } from 'chart.js';
import { NgChartsModule } from 'ng2-charts';
@Component({
  selector: 'app-dashboard',
  standalone: true,           
  imports: [RouterLink,RouterOutlet,CommonModule, FormsModule, NgChartsModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit  {
  
  // ======= Dashboard Counts =======
  doctorCount = 0;
  patientCount = 0;
  appointmentCount = 0;
  donorCount = 0;

  // ======= Data Lists =======
  appointments: Appointment[] = [];
  notifications: AppNotification[] = [];

  // ======= UI States =======
  showNotifications = false;
  isLoading = true;

  // ======= Chart Data =======
  appointmentChartLabels: string[] = [];
  appointmentChartData: ChartData<'bar'> = { labels: [], datasets: [] };
  userChartLabels: string[] = [];
  userChartData: ChartData<'doughnut'> = { labels: [], datasets: [] };

  constructor(private service: DashboardService, private router: Router) {}

  ngOnInit(): void {
    this.loadDashboardData();
    this.loadAnalytics();            
    // Auto-refresh notifications every 30 seconds
    setInterval(() => this.refreshNotifications(), 30000);
  }

  // ================== Load Dashboard Data ==================
  private loadDashboardData(): void {
    this.service.getCounts().subscribe({
      next: (res) => {
        this.doctorCount = res.doctors ?? 0;
        this.patientCount = res.patients ?? 0;
        this.appointmentCount = res.appointments ?? 0;
        this.donorCount = res.donors ?? 0;
      },
      error: (err) => console.error('❌ Error fetching counts:', err)
    });

    this.service.getUpcomingAppointments().subscribe({
      next: (res) => (this.appointments = res),
      error: (err) => console.error('❌ Error fetching appointments:', err)
    });

    this.service.getNotifications().subscribe({
      next: (res) => (this.notifications = res),
      error: (err) => console.error('❌ Error loading notifications:', err)
    });
  }

  // ================== Load Analytics Data (Charts) ==================
  private loadAnalytics(): void {
    this.service.getAnalytics().subscribe({
      next: (data) => {
        if (!data) return;

        // 1️⃣ Doctors vs Patients Chart
        const doctors = data.userDistribution?.doctors ?? 0;
        const patients = data.userDistribution?.patients ?? 0;
        this.userChartLabels = ['Doctors', 'Patients'];
        this.userChartData = {
          labels: this.userChartLabels,
          datasets: [
            {
              label: 'Users',
              data: [doctors, patients],
              backgroundColor: ['#1565c0', '#00bfa6'],
              hoverBackgroundColor: ['#1976d2', '#00d4b4']
            }
          ]
        };

        // 2️⃣ Appointments per Day Chart
       const apptPerDay = data.appointmentsPerDay || {};
this.appointmentChartLabels = Object.keys(apptPerDay);
const values = Object.values(apptPerDay).map(v => Number(v)) as number[];

this.appointmentChartData = {
  labels: this.appointmentChartLabels,
  datasets: [
    {
      label: 'Appointments This Week',
      data: values,
      backgroundColor: '#1976d2',
      borderRadius: 6
    }
  ]
};
      },
      error: (err) => console.error('❌ Error fetching analytics:', err),
      complete: () => (this.isLoading = false)
    });
  }

  // ================== Refresh Notifications ==================
  private refreshNotifications(): void {
    this.service.getNotifications().subscribe({
      next: (res) => (this.notifications = res),
      error: (err) => console.error('❌ Notification refresh failed:', err)
    });
  }

  // ================== Toggle Notifications ==================
  toggleNotifications(): void {
    this.showNotifications = !this.showNotifications;
    if (this.showNotifications) {
      this.notifications.forEach((n) => (n.read = true));
    }
  }

  // ================== Logout ==================
  logout(): void {
    const confirmLogout = confirm('Are you sure you want to logout?');
    if (confirmLogout) {
      localStorage.clear();
      this.router.navigate(['/login']);
    }
  }
}