import { Component, OnInit } from '@angular/core';
import { Appoint, AppointmentService } from '../../services/appointment-services';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-appointment',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './appointment.html',
  styleUrl: './appointment.css'
})
export class Appointment implements OnInit {

  // Data lists
  appointments: Appoint[] = [];
  patients: any[] = [];
  doctors: any[] = [];

  // Form fields
  selectedPatient: any = '';
  selectedDoctor: any = '';
  selectedDate: string = '';
  selectedTime: string = '';
  editingAppointment: Appoint | null = null;

  //  Approve modal fields
  showApproveModal = false;
  approveDate: string = '';
  approveTime: string = '';
  approveDoctor: any = null;
  selectedAppointmentForApproval: Appoint | null = null;

  //  UI states
  isLoading = false;
  errorMessage = '';

  constructor(private appointmentService: AppointmentService) {}

  ngOnInit(): void {
    this.loadDropdownData();
    this.getAllAppointments();
  }

  //  Fetch all appointments
  getAllAppointments(): void {
    this.isLoading = true;
    this.appointmentService.getAppointments().subscribe({
      next: (data) => {
        this.appointments = (data || []).sort((a, b) => (b.id || 0) - (a.id || 0));
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Error fetching appointments:', err);
        this.errorMessage = 'Failed to load appointments.';
        this.isLoading = false;
      }
    });
  }

  // Load dropdown data
  loadDropdownData(): void {
    this.appointmentService.getAllPatients().subscribe({
      next: (data: any) => (this.patients = data || []),
      error: (err) => console.error('Error loading patients:', err)
    });

 this.appointmentService.getAllDoctors().subscribe({
  next: (data: any) => {
    this.doctors = data || [];
    console.log('Doctors fetched from backend:', this.doctors);
  },
  error: (err) => console.error('Error loading doctors:', err)
});
  }

  // Book / Update appointment
  bookAppointment(): void {
    if (!this.selectedPatient || !this.selectedDoctor || !this.selectedDate || !this.selectedTime) {
      alert(' Please fill all fields before booking.');
      return;
    }

    const appointment: Appoint = {
      id: this.editingAppointment?.id,
      patientName: this.selectedPatient.name || this.selectedPatient,
      doctorName: this.selectedDoctor.name || this.selectedDoctor,
      date: this.selectedDate,
      time: this.selectedTime,
      status: 'APPROVED',
      createdBy: 'ADMIN'
    };

    if (this.editingAppointment?.id) {
      //  Update
      this.appointmentService.updateAppointment(this.editingAppointment.id, appointment).subscribe({
        next: () => {
          alert('Appointment updated successfully!');
          this.getAllAppointments();
          this.clearForm();
        },
        error: (err) => console.error('Error updating appointment:', err)
      });
    } else {
      // Add new
      this.appointmentService.addAppointment(appointment).subscribe({
        next: () => {
          alert(' Appointment added successfully!');
          this.getAllAppointments();
          this.clearForm();
        },
        error: (err) => console.error('Error adding appointment:', err)
      });
    }
  }

  // Edit existing appointment
  editAppointment(app: Appoint): void {
    this.selectedPatient = this.patients.find(p => p.name === app.patientName) || app.patientName;
    this.selectedDoctor = this.doctors.find(d => d.name === app.doctorName) || app.doctorName;
    this.selectedDate = app.date;
    this.selectedTime = app.time;
    this.editingAppointment = app;
  }

  // Delete appointment
  deleteAppointment(app: Appoint): void {
    if (confirm('Are you sure you want to delete this appointment?')) {
      this.appointmentService.deleteAppointment(app.id!).subscribe({
        next: () => {
          alert(' Appointment deleted successfully.');
          this.getAllAppointments();
        },
        error: (err) => console.error('Error deleting appointment:', err)
      });
    }
  }

  //  Clear form
  clearForm(): void {
    this.selectedPatient = '';
    this.selectedDoctor = '';
    this.selectedDate = '';
    this.selectedTime = '';
    this.editingAppointment = null;
  }

  // Open Approve Modal
  openApproveModal(app: Appoint): void {
    this.selectedAppointmentForApproval = app;
    this.approveDate = app.date || '';
    this.approveTime = app.time || '';
    this.approveDoctor = null; // reset previous selection
    this.showApproveModal = true;
  }

  // Close Approve Modal
  closeApproveModal(): void {
    this.showApproveModal = false;
    this.selectedAppointmentForApproval = null;
    this.approveDate = '';
    this.approveTime = '';
    this.approveDoctor = null;
  }

  //  Confirm Approval (with strong validation)
 confirmApproval(): void {
  if (!this.selectedAppointmentForApproval) {
    alert(' No appointment selected for approval.');
    return;
  }

  if (!this.approveDate || !this.approveTime) {
    alert(' Please select date and time.');
    return;
  }

  if (!this.approveDoctor) {
    alert(' Please select a doctor.');
    return;
  }

  const payload = {
    appointmentDate: this.approveDate,
    appointmentTime: this.approveTime,
    doctorId: this.approveDoctor.id
  };

  console.log(' Approve Payload:', payload);

  this.appointmentService
    .approveAppointment(this.selectedAppointmentForApproval.id!, payload)
    .subscribe({
      next: () => {
        alert(' Appointment approved successfully!');
        this.closeApproveModal();
        this.getAllAppointments();
      },
      error: (err) => {
        console.error(' Error approving appointment:', err);
        const errorMsg = err.error?.message || err.message || 'Unknown error occurred.';
        alert('Error approving appointment: ' + errorMsg);
      }
    });
}
  //  Decline Appointment
  declineAppointment(app: Appoint): void {
    const reason = prompt('Enter reason for declining this appointment:');
    if (!reason) return;

    this.appointmentService.declineAppointment(app.id!, { reason }).subscribe({
      next: () => {
        alert(' Appointment declined successfully.');
        this.getAllAppointments();
      },
      error: (err) => console.error('Error declining appointment:', err)
    });
  }
  markCompleted(id: number): void {
  if (!confirm(' Are you sure you want to mark this appointment as completed?')) return;

  this.appointmentService.markAsCompleted(id).subscribe({
    next: () => {
      alert(' Appointment marked as completed!');
      this.getAllAppointments(); // Refresh table
    },
    error: (err) => {
      console.error(' Error marking completed:', err);
      alert('Failed to mark appointment as completed.');
    }
  });
}
}