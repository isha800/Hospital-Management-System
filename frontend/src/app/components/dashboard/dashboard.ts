import { Component, OnInit } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { AppNotification, Appointment, DashboardService } from '../../services/dashboard-service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ChartConfiguration, ChartData } from 'chart.js';
import { NgChartsModule } from 'ng2-charts';
import { NotificationService } from '../../services/notification-service';
@Component({
  selector: 'app-dashboard',
  standalone: true,           
  imports: [RouterLink,RouterOutlet,CommonModule, FormsModule, NgChartsModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit  {
  
   // Dashboard Counts 
  doctorCount = 0;
  patientCount = 0;
  appointmentCount = 0;
  donorCount = 0;

  //  Data Lists 
  appointments: Appointment[] = [];
  notifications: AppNotification[] = [];

  //  UI States
  showNotifications = false;
  isLoading = true;

  //  Notification Form 
  targetEmail = '';
  message = '';
  sendingNotification = false;


  appointmentChartLabels: string[] = [];
  appointmentChartData: ChartData<'bar'> = { labels: [], datasets: [] };
  userChartLabels: string[] = [];
  userChartData: ChartData<'pie'> = { labels: [], datasets: [] };
  weeklyChartData: ChartData<'line'> = { labels: [], datasets: [] };

  //  Chart Options (matches Doctor Dashboard) 
  chartOptions: ChartConfiguration['options'] = {
    responsive: true,
    plugins: {
      legend: { position: 'bottom' },
      tooltip: { mode: 'index', intersect: false },
    },
    scales: {
      x: { grid: { color: 'rgba(0,0,0,0.05)' } },
      y: { grid: { color: 'rgba(0,0,0,0.05)' }, beginAtZero: true },
    },
  };

  // AI Prediction (optional) 
  aiPrediction = {
    total: 24,
    trend: 12,
  };

  constructor(
    private service: DashboardService,
    private notificationService: NotificationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadDashboardData();
    this.loadAnalytics();
     this.loadForecast();

    // Auto-refresh notifications every 30 seconds
    setInterval(() => this.refreshNotifications(), 30000);
  }

  //  Load Dashboard Data 
  private loadDashboardData(): void {
    this.service.getCounts().subscribe({
      next: (res) => {
        this.doctorCount = res.doctors ?? 0;
        this.patientCount = res.patients ?? 0;
        this.appointmentCount = res.appointments ?? 0;
        this.donorCount = res.donors ?? 0;
      },
      error: (err) => console.error('Error fetching counts:', err),
    });

    this.service.getUpcomingAppointments().subscribe({
      next: (res) => (this.appointments = res),
      error: (err) => console.error('Error fetching appointments:', err),
    });

    this.service.getNotifications().subscribe({
      next: (res) => (this.notifications = res),
      error: (err) => console.error('Error loading notifications:', err),
    });
  }
  //  Load Analytics Data (Charts) 
private loadAnalytics(): void {
  this.service.getAnalytics().subscribe({
    next: (data) => {
      if (!data) return;

      // Doctors vs Patients Chart (Pie)
      const doctors = data.userDistribution?.doctors ?? 0;
      const patients = data.userDistribution?.patients ?? 0;

      this.userChartLabels = ['Doctors', 'Patients'];
      this.userChartData = {
        labels: this.userChartLabels,
        datasets: [
          {
            label: 'Users',
            data: [doctors, patients],
            backgroundColor: ['#16a34a', '#facc15'],
            hoverBackgroundColor: ['#15803d', '#eab308'],
            borderWidth: 1,
          },
        ],
      };

      //  Appointments Per Day (Bar)
      const apptPerDay = data.appointmentsPerDay || {};
      const apptLabels = Object.keys(apptPerDay);
      const apptValues = Object.values(apptPerDay).map((v) => Number(v)) as number[];

      this.appointmentChartData = {
        labels: apptLabels,
        datasets: [
          {
            label: 'Appointments This Week',
            data: apptValues,
            backgroundColor: 'rgba(37,99,235,0.8)',
            borderRadius: 8,
          },
        ],
      };

    
     const weeklyTrends = data.weeklyAppointments || data.weeklyTrends || {};

    
      if (Object.keys(weeklyTrends).length > 0) {
        this.weeklyChartData = {
          labels: Object.keys(weeklyTrends),
          datasets: [
            {
              label: 'Weekly Appointments',
              data: Object.values(weeklyTrends).map((v) => Number(v)),
              fill: true,
              tension: 0.4,
              borderColor: '#2563eb',
              backgroundColor: 'rgba(37,99,235,0.1)',
              pointBackgroundColor: '#2563eb',
            },
          ],
        };
      } else {
       
        this.weeklyChartData = { labels: [], datasets: [] };
      }
    },
    error: (err) => console.error('Error fetching analytics:', err),
    complete: () => (this.isLoading = false),
  });
}

  private refreshNotifications(): void {
    this.service.getNotifications().subscribe({
      next: (res) => (this.notifications = res),
      error: (err) => console.error('Notification refresh failed:', err),
    });
  }

 
  sendNotification(): void {
    if (!this.targetEmail.trim() || !this.message.trim()) {
      alert(' Please fill in both email and message fields.');
      return;
    }

    this.sendingNotification = true;
    const payload = {
      targetEmail: this.targetEmail,
      targetRole: 'PATIENT',
      message: this.message,
    };

    this.notificationService.sendNotification(payload).subscribe({
      next: () => {
        alert(' Notification sent successfully!');
        this.targetEmail = '';
        this.message = '';
      },
      error: (err) => {
        console.error('Error sending notification:', err);
        alert(' Failed to send notification.');
      },
      complete: () => (this.sendingNotification = false),
    });
  }

 
  toggleNotifications(): void {
    this.showNotifications = !this.showNotifications;
    if (this.showNotifications) {
      this.notifications.forEach((n) => (n.read = true));
    }
  }
  
private loadForecast(): void {
  this.service.getForecast().subscribe({
    next: (res) => {
      this.aiPrediction = res;
    },
    error: (err) => console.error('Error fetching AI forecast:', err)
  });
}

  
  logout(): void {
    const confirmLogout = confirm('Are you sure you want to logout?');
    if (confirmLogout) {
      localStorage.clear();
      this.router.navigate(['/login']);
    }
  }
}