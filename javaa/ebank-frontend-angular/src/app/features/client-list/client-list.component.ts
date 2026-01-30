import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';

interface ClientItem {
  id: number;
  identityNumber: string;
  firstName: string;
  lastName: string;
  email: string;
  address: string;
  login: string;
}

@Component({
  selector: 'app-client-list',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './client-list.component.html',
  styleUrl: './client-list.component.css',
})
export class ClientListComponent implements OnInit {
  clients: ClientItem[] = [];
  keyword = '';
  loading = true;
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.fetchClients('');
  }

  fetchClients(search: string): void {
    this.loading = true;
    this.error = '';
    this.api
      .get<ClientItem[]>('/clients', { keyword: search || undefined })
      .subscribe({
        next: (data) => {
          this.clients = data ?? [];
          this.loading = false;
        },
        error: () => {
          this.error = 'Erreur lors du chargement des clients.';
          this.loading = false;
        },
      });
  }

  onSearch(e: Event): void {
    e.preventDefault();
    this.fetchClients(this.keyword);
  }
}
