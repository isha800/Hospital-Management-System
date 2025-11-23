import { Component,  OnInit } from '@angular/core';
import { DoctorService, doc} from '../../services/doctor-service';
import { CommonModule, NgFor } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-doctor',
  standalone: true,           
  imports: [CommonModule, FormsModule],  
  templateUrl: './doctor.html',
  styleUrl: './doctor.css'
})
export class Doctor implements OnInit {
  doctors: doc[] = [];

  //  Added `email` field
  newDoctor: doc = { name: '', specialization: '', email: '', contact: '' };

  isEditing: boolean = false;
  editingId: number | null = null;
  doctor: any;

  constructor(private doctorService: DoctorService) {}

  ngOnInit(): void {
    this.getAllDoctors();
  }

  //  Fetch all doctors
  getAllDoctors(): void {
    this.doctorService.getDoctors().subscribe((data) => {
      this.doctors = data;
    });
  }

  //  Add new doctor
  addDoctor(): void {
    if (!this.newDoctor.name || !this.newDoctor.specialization || !this.newDoctor.contact || !this.newDoctor.email) {
      alert('Please fill all fields');
      return;
    }

    this.doctorService.addDoctor(this.newDoctor).subscribe({
      next: () => {
        alert('Doctor added successfully.');
        this.getAllDoctors();
        this.newDoctor = { name: '', specialization: '', email: '', contact: '' };
      },
      error: (err) => {
        if (err.status === 400) {
          alert('Doctor with this email already exists.');
        } else {
          alert('Error adding doctor.');
        }
        console.error(err);
      }
    });
  }

  //  Edit existing doctor
  editDoctor(doctor: doc): void {
    this.newDoctor = { ...doctor };
    this.isEditing = true;
    this.editingId = doctor.id || null;
  }

  //  Update doctor
  updateDoctor(): void {
    if (this.editingId !== null) {
      this.doctorService.updateDoctor(this.editingId, this.newDoctor).subscribe(() => {
        alert('Doctor updated successfully.');
        this.getAllDoctors();
        this.cancelEdit();
      });
    }
  }

  //  Delete doctor
  deleteDoctor(doctor: doc): void {
    if (!doctor.id) {
      alert('Doctor ID missing!');
      return;
    }

    if (confirm('Are you sure you want to delete this doctor?')) {
      this.doctorService.deleteDoctor(doctor.id).subscribe(() => {
        alert('Doctor deleted successfully.');
        this.getAllDoctors();
      });
    }
  }

  //  Cancel editing
  cancelEdit(): void {
    this.newDoctor = { name: '', specialization: '', email: '', contact: '' };
    this.isEditing = false;
    this.editingId = null;
  }
}



