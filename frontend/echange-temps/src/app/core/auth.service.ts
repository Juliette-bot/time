import { HttpClient, HttpParams } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { catchError, Observable, of, switchMap, tap } from 'rxjs';
import { RegisterRequest, User } from './models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  private readonly currentUser = signal<User | null>(null);
  readonly user = this.currentUser.asReadonly();
  readonly isLoggedIn = computed(() => this.currentUser() !== null);
  readonly isAdmin = computed(() => this.currentUser()?.role === 'ADMIN');

  /** Asks the API who is logged in (session cookie). null if nobody. */
  loadCurrentUser(): Observable<User | null> {
    return this.http.get<User>('/api/auth/me').pipe(
      catchError(() => of(null)),
      tap((user) => this.currentUser.set(user)),
    );
  }

  /** Quarkus form login: x-www-form-urlencoded body, empty 200 response */
  login(email: string, password: string): Observable<User | null> {
    const body = new HttpParams().set('email', email).set('password', password);
    return this.http
      .post('/api/auth/login', body, { responseType: 'text' })
      .pipe(switchMap(() => this.loadCurrentUser()));
  }

  register(request: RegisterRequest): Observable<User> {
    return this.http.post<User>('/api/auth/register', request);
  }

  logout(): Observable<unknown> {
    return this.http.post('/api/auth/logout', null).pipe(tap(() => this.currentUser.set(null)));
  }
}
