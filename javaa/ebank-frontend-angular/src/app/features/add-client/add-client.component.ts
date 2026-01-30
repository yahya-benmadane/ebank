import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';

@Component({
  selector: 'app-add-client',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './add-client.component.html',
  styleUrl: './add-client.component.css',
})
export class AddClientComponent {
  form = {
    identityNumber: '',
    firstName: '',
    lastName: '',
    birthDate: '',
    email: '',
    address: '',
  };
  error = '';
  success = '';
  generatedLogin = '';

  constructor(private api: ApiService) {}

  onSubmit(): void {
    this.error = '';
    this.success = '';
    this.generatedLogin = '';

    const f = this.form;
    if (
      !f.identityNumber ||
      !f.firstName ||
      !f.lastName ||
      !f.birthDate ||
      !f.email ||
      !f.address
    ) {
      this.error = 'Tous les champs sont obligatoires.';
      return;
    }

    this.api
      .post<{ login: string }>('/clients', {
        identityNumber: f.identityNumber,
        firstName: f.firstName,
        lastName: f.lastName,
        birthDate: f.birthDate,
        email: f.email,
        address: f.address,
      })
      .subscribe({
        next: (data) => {
          this.success = 'Client créé avec succès.';
          this.generatedLogin = `Identifiants générés : login = ${data.login}. Le mot de passe a été envoyé par e-mail (simulation côté back).`;
          this.form = {
            identityNumber: '',
            firstName: '',
            lastName: '',
            birthDate: '',
            email: '',
            address: '',
          };
        },
        error: (err) => {
          const d = err?.error;
          if (d && typeof d === 'object' && !Array.isArray(d)) {
            const msgs = Object.entries(d)
              .map(([k, v]) => `${k}: ${v}`)
              .join(', ');
            this.error = `Erreurs de validation: ${msgs}`;
          } else if (typeof d === 'string') {
            this.error = d;
          } else {
            this.error = 'Erreur de communication avec le serveur.';
          }
        },
      });
  }
}
