import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css',
})
export class LoginComponent implements OnInit {
  login = '';
  password = '';
  error = '';

  constructor(
    private auth: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    if (this.auth.isAuthenticated()) {
      const user = this.auth.user();
      if (user?.mustChangePassword) {
        this.router.navigate(['/change-password']);
      } else if (user?.role === 'CLIENT') {
        this.router.navigate(['/client/dashboard']);
      } else {
        this.router.navigate(['/agent']);
      }
    }
  }

  onSubmit(): void {
    this.error = '';
    if (!this.login || !this.password) {
      this.error = 'Login et mot de passe sont obligatoires.';
      return;
    }

    this.auth.login(this.login, this.password).subscribe((result) => {
      if (result.success) {
        if (result.role === 'CLIENT') {
          this.router.navigate(['/client/dashboard']);
        } else {
          this.router.navigate(['/agent']);
        }
      } else {
        this.error = result.message ?? 'Login ou mot de passe erronés';
      }
    });
  }
}
