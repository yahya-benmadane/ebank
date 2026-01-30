import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';

interface CreatedAccount {
  rib: string;
  balance: number;
  clientFullName: string;
}

@Component({
  selector: 'app-add-account',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './add-account.component.html',
  styleUrl: './add-account.component.css',
})
export class AddAccountComponent {
  form = {
    rib: '',
    clientIdentityNumber: '',
    initialBalance: '',
  };
  error = '';
  success = '';
  createdAccount: CreatedAccount | null = null;

  constructor(private api: ApiService) {}

  onSubmit(): void {
    this.error = '';
    this.success = '';
    this.createdAccount = null;

    if (
      !this.form.rib ||
      !this.form.clientIdentityNumber ||
      this.form.initialBalance === ''
    ) {
      this.error = 'Tous les champs sont obligatoires.';
      return;
    }

    const balanceNumber = Number(this.form.initialBalance);
    if (isNaN(balanceNumber) || balanceNumber < 0) {
      this.error = 'Le solde initial doit être un nombre positif.';
      return;
    }

    this.api
      .post<CreatedAccount>('/accounts', {
        rib: this.form.rib,
        clientIdentityNumber: this.form.clientIdentityNumber,
        initialBalance: balanceNumber,
      })
      .subscribe({
        next: (data) => {
          this.success = 'Compte bancaire créé avec succès.';
          this.createdAccount = data;
          this.form = { rib: '', clientIdentityNumber: '', initialBalance: '' };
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
