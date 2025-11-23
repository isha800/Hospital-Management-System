import { Component, inject, OnInit } from '@angular/core';
import { DoctorDashboardService } from '../../services/doctor-dashboard-service';
import { HttpErrorResponse } from '@angular/common/http';
import { ChartConfiguration, ChartData } from 'chart.js';
import { NgChartsModule } from 'ng2-charts';
import { CommonModule } from '@angular/common';
interface DoctorStats {
  totalPatients: number;
  todayAppointments: number;
  completedAppointments: number;
  pendingPrescriptions: number;
}

interface UpcomingAppointment {
  patientName: string;
  date: string;
  time: string;
}

interface DashboardResponse {
  stats: DoctorStats;
}
@Component({
  selector: 'app-doctor-home',
  imports: [CommonModule,NgChartsModule ],
  templateUrl: './doctor-home.html',
  styleUrl: './doctor-home.css'
})
export class DoctorHome implements OnInit  {
  private doctorService = inject(DoctorDashboardService);

  /*  Doctor Info  */
  doctor = { name: 'Doctor', email: '' };

  /*  Dashboard Stats  */
  stats: DoctorStats = {
    totalPatients: 0,
    todayAppointments: 0,
    completedAppointments: 0,
    pendingPrescriptions: 0
  };

  /*  Upcoming Appointment */
  nextAppointment: UpcomingAppointment | null = null;

  /* Loading States  */
  isLoading = false;
  isLoadingNext = false;

  /* Chart Data (Line, Pie, Bar)  */
  weeklyChartData: ChartData<'line'> = { labels: [], datasets: [] };
  statusChartData: ChartData<'pie'> = { labels: [], datasets: [] };
  patientChartData: ChartData<'bar'> = { labels: [], datasets: [] };

  chartOptions: ChartConfiguration['options'] = {
    responsive: true,
    animation: { duration: 1500, easing: 'easeOutQuart' },
    plugins: {
      legend: {
        position: 'bottom',
        labels: { font: { size: 13, family: 'Poppins' } }
      }
    },
    scales: {
      x: { grid: { color: 'rgba(0,0,0,0.05)' } },
      y: { grid: { color: 'rgba(0,0,0,0.05)' } }
    }
  };

  /* AI Prediction  */
  aiPrediction = { total: 0, trend: 0 };

  /*  Lifecycle  */
  ngOnInit(): void {
    const doctorData = JSON.parse(localStorage.getItem('doctorDetails') || '{}');
    if (doctorData.name) this.doctor.name = doctorData.name;
    if (doctorData.email) this.doctor.email = doctorData.email;

    this.loadDashboard();
    this.loadNextAppointment();
    this.loadAnalytics();
    this.loadForecast();
  }

  /*  Load Dashboard Stats  */
  loadDashboard(): void {
    if (!this.doctor.email) return;
    this.isLoading = true;

    this.doctorService.getDoctorStats(this.doctor.email).subscribe({
      next: (data: DashboardResponse) => {
        this.isLoading = false;
        if (data?.stats) this.stats = data.stats;
        else console.warn('Unexpected response:', data);
      },
      error: (error: HttpErrorResponse) => {
        this.isLoading = false;
        console.error('Dashboard load error:', error.message);
      }
    });
  }

  /* Load Upcoming Appointment  */
  loadNextAppointment(): void {
    if (!this.doctor.email) return;
    this.isLoadingNext = true;

    this.doctorService.getNextAppointment(this.doctor.email).subscribe({
      next: (data: UpcomingAppointment | null) => {
        this.isLoadingNext = false;
        this.nextAppointment = data || null;
      },
      error: (error: HttpErrorResponse) => {
        this.isLoadingNext = false;
        console.error('Error loading next appointment:', error.message);
        this.nextAppointment = null;
      }
    });
  }

  /*  Load Analytics Data (Charts) */
  loadAnalytics(): void {
    if (!this.doctor.email) return;

    this.doctorService.getDoctorAnalytics(this.doctor.email).subscribe({
      next: (data: any) => {
         console.log('Analytics API Response:', data); 
        // Line Chart (Appointments per Day)
        const days = Object.keys(data.weeklyAppointments || {});
        const counts = Object.values(data.weeklyAppointments || {});

        this.weeklyChartData = {
          labels: days,
          datasets: [
            {
              data: counts as number[],
              label: 'Appointments',
              fill: true,
              tension: 0.4,
              borderColor: '#2563eb',
              backgroundColor: 'rgba(37,99,235,0.1)',
              pointBackgroundColor: '#2563eb'
            }
          ]
        };

        // Pie Chart (Completed vs Pending)
        const completed = data.statusDistribution?.completed ?? 0;
        const pending = data.statusDistribution?.pending ?? 0;

        this.statusChartData = {
          labels: ['Completed', 'Pending'],
          datasets: [
            {
              data: [completed, pending],
              backgroundColor: ['#16a34a', '#facc15'],
              hoverBackgroundColor: ['#15803d', '#eab308']
            }
          ]
        };

        // Bar Chart (Patient Growth)
        const growthData = data.patientGrowth || {};

// Define a fixed order for months
const monthOrder = ['JAN', 'FEB', 'MAR', 'APR', 'MAY', 'JUN', 'JUL', 'AUG', 'SEP', 'OCT', 'NOV', 'DEC'];

// Filter backend months that actually exist
const sortedMonths = monthOrder.filter(month => growthData.hasOwnProperty(month));

// Map values in correct order
const sortedGrowth = sortedMonths.map(month => growthData[month]);

// Log to verify
console.log('Bar Chart Labels:', sortedMonths);
console.log('Bar Chart Data:', sortedGrowth);

// Set data for Chart.js
this.patientChartData = {
  labels: sortedMonths.map(m => m.charAt(0) + m.slice(1).toLowerCase()), // e.g. "Jun", "Jul"
  datasets: [
    {
      data: sortedGrowth as number[],
      label: 'Patients',
      backgroundColor: '#3b82f6',
      borderRadius: 6,
    }
  ]
};
      },
      error: (err) => console.error('Error loading analytics:', err)
    });
  }

  /*  Load AI Forecast */
  loadForecast(): void {
    this.doctorService.getAIForecast(this.doctor.email).subscribe({
      next: (res) => (this.aiPrediction = res),
      error: (err) => console.error('Error fetching AI forecast:', err)
    });
  }

  /*  Time & Date Formatters */
  formatAppointmentTime(time: string): string {
    if (!time) return '';
    try {
      const date = new Date(`1970-01-01T${time}`);
      return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    } catch {
      return time;
    }
  }

  formatAppointmentDate(dateStr: string): string {
    if (!dateStr) return '';
    try {
      const date = new Date(dateStr);
      return date.toLocaleDateString('en-GB', {
        day: '2-digit',
        month: 'short',
        year: 'numeric'
      });
    } catch {
      return dateStr;
    }
  }

  /* Logout  */
  logout(): void {
    localStorage.removeItem('doctorDetails');
    window.location.href = '/login';
  }
}