import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { switchMap } from 'rxjs';
import { AuthService } from '../../core/auth.service';
import { ApiError } from '../../core/models';

@Component({
  selector: 'app-register',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './register.html',
})
export class Register {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly form = inject(NonNullableFormBuilder).group({
    firstName: ['', Validators.required],
    lastName: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    postalCode: ['', [Validators.required, Validators.pattern(/^[0-9]{5}$/)]],
    password: ['', [Validators.required, Validators.minLength(12), Validators.maxLength(72)]],
  });
  protected readonly error = signal<string | null>(null);
  /** Field errors sent back by the API, e.g. { email: "L'email n'est pas valide" } */
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly loading = signal(false);

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.loading.set(true);
    this.error.set(null);
    this.serverErrors.set({});
    const request = this.form.getRawValue();

    // Account created -> logged in straight away
    this.auth
      .register(request)
      .pipe(switchMap(() => this.auth.login(request.email, request.password)))
      .subscribe({
        next: () => this.router.navigateByUrl('/'),
        error: (err: HttpErrorResponse) => {
          const apiError = err.error as ApiError | null;
          this.error.set(apiError?.message ?? 'Une erreur est survenue, réessayez.');
          this.serverErrors.set(
            Object.fromEntries((apiError?.violations ?? []).map((v) => [v.field, v.message])),
          );
          this.loading.set(false);
        },
      });
  }
}
