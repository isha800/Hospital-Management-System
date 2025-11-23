import { Component, OnInit } from '@angular/core';
import { PatientInfo, PatientService } from '../../services/patient-service';
import { FormsModule } from '@angular/forms';
import { CommonModule} from '@angular/common';

@Component({
  selector: 'app-patient',
  imports: [FormsModule,CommonModule],
  templateUrl: './patient.html',
  styleUrl: './patient.css'
})
export class Patient implements OnInit {
 
     patients: PatientInfo[] = [];

  newPatient: PatientInfo = {
    name: '',
    age: null as any,
    gender: '',
    email: '',
    contact: ''
  };

  isEditMode: boolean = false;
  editId: number | null = null;
  isLoading: boolean = false;

  constructor(private patientService: PatientService) {}

  ngOnInit(): void {
    this.loadPatients();
  }

  /** Load all patients initially */
  loadPatients(): void {
    this.isLoading = true;
    this.patientService.getPatients().subscribe({
      next: (data) => (this.patients = data),
      error: (err) => console.error('Error loading patients:', err),
      complete: () => (this.isLoading = false)
    });
  }

  /**  Add or Update patient */
  addOrUpdatePatient(): void {
  if (!this.newPatient.name || !this.newPatient.email) {
    alert('Please fill in all required fields.');
    return;
  }

  this.isLoading = true;

  // Convert to backend-friendly structure
  const payload = {
    ...this.newPatient,
    doctor: this.newPatient.doctorId ? { id: this.newPatient.doctorId } : null,
    user: this.newPatient.userId ? { id: this.newPatient.userId } : null
  };

  if (this.isEditMode && this.editId !== null) {
    this.patientService.updatePatient(this.editId, payload).subscribe({
      next: (updated) => {
        alert('Patient updated successfully.');
        this.patients = this.patients.map(p =>
          p.id === this.editId ? { ...p, ...updated } : p
        );
        this.resetForm();
      },
      error: (err) => {
        console.error('Error updating patient:', err);
        alert('Error updating patient.');
      },
      complete: () => (this.isLoading = false)
    });
  } else {
    this.patientService.addPatient(payload).subscribe({
      next: (created) => {
        alert('Patient added successfully.');
        this.patients.push(created);
        this.resetForm();
      },
      error: (err) => {
        console.error('Error adding patient:', err);
        if (err.status === 400) {
          alert('Patient with this email already exists.');
        } else {
          alert('Error adding patient.');
        }
      },
      complete: () => (this.isLoading = false)
    });
  }
}

 
  editPatient(patient: PatientInfo): void {
    this.newPatient = { ...patient };
    this.isEditMode = true;
    this.editId = patient.id!;
  }

 
 deletePatient(patient: PatientInfo): void {
  if (!patient || !patient.id) {
    alert('Patient ID is missing!');
    return;
  }

  if (confirm(`Are you sure you want to delete patient "${patient.name}"?`)) {
    this.patientService.deletePatient(patient.id).subscribe({
      next: () => {
       
        this.patients = this.patients.filter(p => p.id !== patient.id);
        alert('Patient deleted successfully.');
      },
      error: (err) => {
        console.error('Error deleting patient:', err);
        alert('Error deleting patient. Please try again.');
      }
    });
  }
}


  resetForm(): void {
    this.newPatient = {
      name: '',
      age: null as any,
      gender: '',
      email: '',
      contact: ''
    };
    this.isEditMode = false;
    this.editId = null;
  }
}