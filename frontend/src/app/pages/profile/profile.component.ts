import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './profile.component.html'
})
export class ProfileComponent {
  currentPassword = '';
  newPassword = '';
  message = '';

  constructor(public auth: AuthService) {}

  changePassword() {
    this.auth.changePassword(this.currentPassword, this.newPassword).subscribe({
      next: () => {
        this.message = 'Mot de passe modifie avec succes';
        this.currentPassword = '';
        this.newPassword = '';
      },
      error: err => this.message = err.error?.message || 'Erreur'
    });
  }
}
