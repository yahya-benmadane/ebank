import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';

interface AccountSummary {
  id: number;
  rib: string;
  balance: number;
}

interface OperationItem {
  id: number;
  date: string;
  label: string;
  type: string;
  amount: number;
}

interface DashboardResponse {
  accounts: AccountSummary[];
  selectedAccountRib?: string;
  operations?: {
    content: OperationItem[];
    page: number;
    totalPages: number;
  };
}

@Component({
  selector: 'app-dashboard-client',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './dashboard-client.component.html',
  styleUrl: './dashboard-client.component.css',
})
export class DashboardClientComponent implements OnInit {
  accounts: AccountSummary[] = [];
  selectedRib = '';
  operations: OperationItem[] = [];
  page = 0;
  size = 10;
  totalPages = 0;
  loading = true;
  error = '';

  constructor(
    private api: ApiService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.fetchDashboard(null, 0);
  }

  fetchDashboard(ribParam: string | null, pageParam: number): void {
    this.loading = true;
    this.error = '';
    this.api
      .get<DashboardResponse>('/client/dashboard', {
        accountRib: ribParam ?? undefined,
        page: pageParam,
        size: this.size,
      })
      .subscribe({
        next: (data) => {
          const list = data.accounts ?? [];
          this.accounts = list;
          this.selectedRib = data.selectedAccountRib ?? list[0]?.rib ?? '';
          if (data.operations) {
            this.operations = data.operations.content ?? [];
            this.page = data.operations.page;
            this.totalPages = data.operations.totalPages;
          } else {
            this.operations = [];
            this.page = 0;
            this.totalPages = 0;
          }
          this.loading = false;
        },
        error: (err) => {
          if (err?.status === 401) {
            this.router.navigate(['/login']);
          } else {
            this.error = err?.error ?? 'Erreur lors du chargement du tableau de bord';
          }
          this.loading = false;
        },
      });
  }

  onAccountChange(rib: string): void {
    this.selectedRib = rib;
    this.fetchDashboard(rib, 0);
  }

  prevPage(): void {
    if (this.page > 0) {
      this.fetchDashboard(this.selectedRib, this.page - 1);
    }
  }

  nextPage(): void {
    if (this.page < this.totalPages - 1) {
      this.fetchDashboard(this.selectedRib, this.page + 1);
    }
  }

  get selectedAccount(): AccountSummary | undefined {
    return this.accounts.find((a) => a.rib === this.selectedRib);
  }

  goToTransfer(): void {
    this.router.navigate(['/transfers/new'], { state: { fromRib: this.selectedRib } });
  }

  formatDate(dateStr: string): string {
    if (!dateStr) return '';
    return new Date(dateStr).toLocaleString();
  }
}
