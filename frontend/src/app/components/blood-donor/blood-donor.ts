import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Donor } from '../../models/donor.model';
import { DonorService } from '../../services/donor-service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-blood-donor',
  standalone: true,
  imports: [CommonModule, FormsModule,ReactiveFormsModule],
  templateUrl: './blood-donor.html',
  styleUrl: './blood-donor.css'
})
export class BloodDonor implements OnInit {
  donorForm!: FormGroup;
  donors: Donor[] = [];
  filteredDonors: Donor[] = [];
  bloodGroups = ['A+', 'A-', 'B+', 'B-', 'O+', 'O-', 'AB+', 'AB-'];
  searchTerm: string = '';
  isLoading = false;
  message = '';
  isDarkMode = false;

  constructor(private fb: FormBuilder, private donorService: DonorService) {}

  ngOnInit(): void {
    this.donorForm = this.fb.group({
      name: ['', [Validators.required, Validators.maxLength(100)]],
      bloodGroup: ['', Validators.required],
      city: ['', [Validators.required, Validators.maxLength(50)]],
      contactNo: ['', [Validators.required, Validators.pattern('^[0-9+\\- ]{7,20}$')]]
    });

    this.loadDonors();
  }

 toggleDarkMode() {
  this.isDarkMode = !this.isDarkMode;
  if (this.isDarkMode) {
    document.body.classList.add('dark-mode');
  } else {
    document.body.classList.remove('dark-mode');
  }
}

  loadDonors(group?: string) {
    this.isLoading = true;
    this.donorService.getDonors(group).subscribe({
      next: data => {
        this.donors = data;
        this.filteredDonors = data;
        this.isLoading = false;
      },
      error: err => {
        console.error(err);
        this.message = 'Failed to load donors';
        this.isLoading = false;
      }
    });
  }

  submit() {
    if (this.donorForm.invalid) return;
    this.isLoading = true;
    const donor: Donor = this.donorForm.value;
    this.donorService.createDonor(donor).subscribe({
      next: () => {
        this.message = '✅ Donor added successfully';
        this.donorForm.reset();
        this.loadDonors();
      },
      error: err => {
        console.error(err);
        this.message = '❌ Failed to add donor';
        this.isLoading = false;
      }
    });
  }

  filterByGroup(group?: string) {
    this.loadDonors(group);
  }

  applySearch() {
    const term = this.searchTerm.toLowerCase();
    this.filteredDonors = this.donors.filter(
      d => d.name.toLowerCase().includes(term) || d.city.toLowerCase().includes(term)
    );
  }

  deleteDonor(id?: number) {
    if (!id) return;
    if (!confirm('Delete this donor?')) return;
    this.donorService.deleteDonor(id).subscribe({
      next: () => {
        this.message = '🗑️ Donor deleted';
        this.loadDonors();
      },
      error: err => {
        console.error(err);
        this.message = '❌ Failed to delete donor';
      }
    });
  }
}