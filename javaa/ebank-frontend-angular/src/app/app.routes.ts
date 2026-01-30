import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { LoginComponent } from './features/login/login.component';
import { AgentHomeComponent } from './features/agent-home/agent-home.component';
import { AddClientComponent } from './features/add-client/add-client.component';
import { AddAccountComponent } from './features/add-account/add-account.component';
import { ClientListComponent } from './features/client-list/client-list.component';
import { DashboardClientComponent } from './features/dashboard-client/dashboard-client.component';
import { NewTransferComponent } from './features/new-transfer/new-transfer.component';
import { ChangePasswordComponent } from './features/change-password/change-password.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  {
    path: 'client/dashboard',
    component: DashboardClientComponent,
    canActivate: [authGuard(['CLIENT'])],
  },
  {
    path: 'agent',
    component: AgentHomeComponent,
    canActivate: [authGuard(['AGENT_GUICHET', 'ADMIN'])],
  },
  {
    path: 'clients/new',
    component: AddClientComponent,
    canActivate: [authGuard(['AGENT_GUICHET', 'ADMIN'])],
  },
  {
    path: 'accounts/new',
    component: AddAccountComponent,
    canActivate: [authGuard(['AGENT_GUICHET', 'ADMIN'])],
  },
  {
    path: 'clients',
    component: ClientListComponent,
    canActivate: [authGuard(['AGENT_GUICHET', 'ADMIN'])],
  },
  {
    path: 'transfers/new',
    component: NewTransferComponent,
    canActivate: [authGuard(['CLIENT'])],
  },
  {
    path: 'change-password',
    component: ChangePasswordComponent,
    canActivate: [authGuard()],
  },
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: '**', redirectTo: '/login' },
];
