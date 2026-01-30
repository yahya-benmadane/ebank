import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-change-password',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './change-password.component.html',
  styleUrl: './change-password.component.css',
})
export class ChangePasswordComponent {
  oldPassword = '';
  newPassword = '';
  confirm = '';
  error = '';
  success = '';

  constructor(
    private api: ApiService,
    private auth: AuthService,
    private router: Router
  ) {}

  onSubmit(): void {
    this.error = '';
    this.success = '';
    if (!this.oldPassword || !this.newPassword || !this.confirm) {
      this.error = 'Tous les champs sont obligatoires.';
      return;
    }
    if (this.newPassword !== this.confirm) {
      this.error = 'La confirmation ne correspond pas au nouveau mot de passe.';
      return;
    }
    if (this.newPassword.length < 4) {
      this.error = 'Le nouveau mot de passe doit contenir au moins 4 caracteres.';
      return;
    }
    this.api
      .post<string | { message: string }>('/auth/change-password', {
        oldPassword: this.oldPassword,
        newPassword: this.newPassword,
      })
      .subscribe({
        next: (data) => {
          this.success = typeof data === 'string' ? data : 'Mot de passe mis a jour.';
          this.auth.markPasswordChanged();
          const user = this.auth.user();
          setTimeout(() => {
            this.router.navigate(user?.role === 'CLIENT' ? ['/client/dashboard'] : ['/agent']);
          }, 800);
        },
        error: (err) => {
          this.error = typeof err?.error === 'string' ? err.error : 'Erreur changement mot de passe.';
        },
      });
  }
}
