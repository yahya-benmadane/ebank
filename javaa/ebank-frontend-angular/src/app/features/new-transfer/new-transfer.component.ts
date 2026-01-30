import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ApiService } from '../../core/services/api.service';

interface AccountSummary {
  id: number;
  rib: string;
  balance: number;
}

interface DashboardResponse {
  accounts: AccountSummary[];
  selectedAccountRib?: string;
}

interface TransferResponse {
  fromRib: string;
  toRib: string;
  amount: number;
  motif: string;
  date: string;
  fromNewBalance: number;
}

@Component({
  selector: 'app-new-transfer',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './new-transfer.component.html',
  styleUrl: './new-transfer.component.css',
})
export class NewTransferComponent implements OnInit {
  accounts: AccountSummary[] = [];
  fromRib = '';
  toRib = '';
  amount = '';
  motif = '';
  loading = true;
  submitting = false;
  error = '';
  success = '';
  transferInfo: TransferResponse | null = null;

  constructor(private api: ApiService, private router: Router) {}

  ngOnInit(): void {
    const state = history.state;
    if (state?.['fromRib']) {
      this.fromRib = state['fromRib'];
    }
    this.loadAccounts();
  }

  loadAccounts(): void {
    this.loading = true;
    this.error = '';
    this.api.get<DashboardResponse>('/client/dashboard', { page: 0, size: 1 }).subscribe({
      next: (data) => {
        const list = data.accounts ?? [];
        this.accounts = list;
        const state = (window.history.state || {}) as { fromRib?: string };
        let initialRib = data.selectedAccountRib ?? list[0]?.rib ?? '';
        if (state.fromRib && list.some((a) => a.rib === state.fromRib)) {
          initialRib = state.fromRib;
        }
        this.fromRib = initialRib;
        this.loading = false;
      },
      error: (err) => {
        if (err?.status === 401) this.router.navigate(['/login']);
        else this.error = err?.error ?? 'Erreur chargement comptes';
        this.loading = false;
      },
    });
  }

  onSubmit(): void {
    this.error = '';
    this.success = '';
    this.transferInfo = null;
    if (!this.fromRib || !this.toRib || !this.amount || !this.motif) {
      this.error = 'Tous les champs sont obligatoires.';
      return;
    }
    if (this.fromRib === this.toRib) {
      this.error = 'RIB emetteur et destinataire doivent etre differents.';
      return;
    }
    const n = Number(this.amount);
    if (isNaN(n) || n <= 0) {
      this.error = 'Montant doit etre strictement positif.';
      return;
    }
    this.submitting = true;
    this.api.post<TransferResponse>('/transfers', { fromRib: this.fromRib, toRib: this.toRib, amount: n, motif: this.motif }).subscribe({
      next: (data) => {
        this.success = 'Virement effectue.';
        this.transferInfo = data;
        this.toRib = '';
        this.amount = '';
        this.motif = '';
        this.submitting = false;
      },
      error: (err) => {
        this.error = typeof err?.error === 'string' ? err.error : 'Erreur virement';
        this.submitting = false;
      },
    });
  }

  get multipleAccounts(): boolean {
    return this.accounts.length > 1;
  }

  trackByRib(_index: number, acc: AccountSummary): string {
    return acc.rib;
  }

  formatDate(s: string): string {
    return s ? new Date(s).toLocaleString() : '';
  }
}
