import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { AuthResponse } from '../models/banking.models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly tokenKey = 'tp05_token';
  private readonly userKey = 'tp05_user';
  private readonly rolesKey = 'tp05_roles';

  currentUser = signal<string | null>(this.getStoredUser());
  roles = signal<string[]>(this.getStoredRoles());

  constructor(private http: HttpClient, private router: Router) {}

  login(username: string, password: string) {
    return this.http.post<AuthResponse>(`${environment.apiUrl}/auth/login`, { username, password }).pipe(
      tap(res => {
        localStorage.setItem(this.tokenKey, res.token);
        localStorage.setItem(this.userKey, res.username);
        localStorage.setItem(this.rolesKey, JSON.stringify(res.roles));
        this.currentUser.set(res.username);
        this.roles.set(res.roles);
      })
    );
  }

  logout() {
    localStorage.removeItem(this.tokenKey);
    localStorage.removeItem(this.userKey);
    localStorage.removeItem(this.rolesKey);
    this.currentUser.set(null);
    this.roles.set([]);
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    return localStorage.getItem(this.tokenKey);
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }

  isAdmin(): boolean {
    return this.roles().includes('ADMIN');
  }

  changePassword(currentPassword: string, newPassword: string) {
    return this.http.post(`${environment.apiUrl}/auth/change-password`, { currentPassword, newPassword });
  }

  private getStoredUser(): string | null {
    return localStorage.getItem(this.userKey);
  }

  private getStoredRoles(): string[] {
    const raw = localStorage.getItem(this.rolesKey);
    return raw ? JSON.parse(raw) : [];
  }
}
