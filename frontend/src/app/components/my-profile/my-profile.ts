import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ProfileService } from '../../services/profile.service';
@Component({
  selector: 'app-my-profile',
  imports: [FormsModule,CommonModule],
  templateUrl: './my-profile.html',
  styleUrl: './my-profile.css'
})
export class MyProfile implements OnInit {
   user: any = {}; // profile info from backend
  email: string = ''; // logged-in user’s email

  // ========= UI STATES =========
  editMode = false;
  isLoading = true;
  successMessage = '';
  errorMessage = '';

  constructor(private profileService: ProfileService) {}

  ngOnInit(): void {
    this.detectLoggedInUser();
  }

  /**
   * ✅ Detect logged-in user safely from localStorage
   */
  private detectLoggedInUser(): void {
    try {
      const storedUser = localStorage.getItem('user');

      // ✅ Prevent parsing invalid JSON
      if (!storedUser || storedUser === 'undefined' || storedUser === 'null') {
        console.warn('⚠️ No valid user data found in localStorage.');
        this.errorMessage = 'User not logged in.';
        this.isLoading = false;
        return;
      }

      const parsedUser = JSON.parse(storedUser);

      // ✅ Validate object & email
      if (parsedUser && parsedUser.email) {
        this.email = parsedUser.email;
        console.log('✅ Logged in as:', this.email);
        this.loadUserProfile();
      } else {
        this.errorMessage = 'Invalid user data.';
        this.isLoading = false;
      }
    } catch (error) {
      console.error('❌ Error reading user from localStorage:', error);
      this.errorMessage = 'Unable to detect logged-in user.';
      this.isLoading = false;
    }
  }

  /**
   * ✅ Load profile from backend
   */
  loadUserProfile(): void {
    if (!this.email) {
      this.errorMessage = 'No user email found.';
      this.isLoading = false;
      return;
    }

    this.isLoading = true;
    this.successMessage = '';
    this.errorMessage = '';

    this.profileService.getProfile(this.email).subscribe({
      next: (data) => {
        this.user = data;
        this.isLoading = false;
        console.log('✅ Profile loaded:', this.user);
      },
      error: (err) => {
        console.error('❌ Failed to load user profile:', err);
        this.errorMessage = err.error?.message || 'Failed to load user profile.';
        this.isLoading = false;
      }
    });
  }

  /**
   * ✅ Enable Edit Mode
   */
  enableEdit(): void {
    this.editMode = true;
    this.successMessage = '';
    this.errorMessage = '';
  }

  /**
   * ✅ Cancel Editing
   */
  cancelEdit(): void {
    this.editMode = false;
    this.successMessage = '';
    this.errorMessage = '';
    this.loadUserProfile();
  }

  /**
   * ✅ Save Updated Profile
   */
  saveProfile(): void {
    if (!this.email) {
      this.errorMessage = 'Cannot save: user not found.';
      return;
    }

    const updatedProfile = { ...this.user, email: this.email };

    this.profileService.updateProfile(updatedProfile).subscribe({
      next: (data) => {
        this.user = data;
        this.editMode = false;
        this.successMessage = '✅ Profile updated successfully!';
        this.errorMessage = '';
        setTimeout(() => (this.successMessage = ''), 4000);
      },
      error: (err) => {
        console.error('❌ Profile update failed:', err);
        this.errorMessage =
          err.error?.message || 'Profile update failed. Please try again.';
      }
    });
  }
}