import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent implements OnInit {
  email: string = '';
  password: string = '';
  errorMessage: string = '';
  isLoading: boolean = false;

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.authService.clearSession();
    this.email = '';
    this.password = '';
    this.errorMessage = '';
  }

  login() {
    this.errorMessage = '';

    const email = this.email.trim();
    const password = this.password.trim();

    if (!email || !password) {
      this.errorMessage = 'Enter email and password';
      return;
    }

    this.isLoading = true;

    this.authService.login(email, password).subscribe({
      next: (user: any) => {
        console.log('Login success:', user);
        this.isLoading = false;

        const role = (user?.role || '').toLowerCase();

        if (role === 'pannelist') {
          this.router.navigate(['/panelist-home']);
        } else if (role === 'recruiter') {
          this.router.navigate(['/home']);
        } else {
          this.router.navigate(['/home']);
        }
      },
      error: (err) => {
        console.error('Login error:', err);
        this.isLoading = false;
        this.errorMessage = 'Invalid email or password';
      }
    });
  }
}
