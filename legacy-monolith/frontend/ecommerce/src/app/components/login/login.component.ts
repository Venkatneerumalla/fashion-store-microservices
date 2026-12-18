import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
})
export class LoginComponent {
  form: FormGroup;
  error = '';
  registerMode = false;

  constructor(
    fb: FormBuilder,
    private auth: AuthService,
    private router: Router,
    private route: ActivatedRoute
  ) {
    this.form = fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(8)]],
    });
  }

  submit() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { email, password } = this.form.value;
    this.error = '';
    const done = () =>
      this.router.navigateByUrl(
        this.route.snapshot.queryParamMap.get('returnUrl') || '/'
      );

    if (this.registerMode) {
      this.auth.register(email, password).subscribe({
        next: () =>
          this.auth.login(email, password).subscribe({
            next: done,
            error: () => (this.error = 'Login failed after registering'),
          }),
        error: (e) =>
          (this.error =
            e.status === 409
              ? 'This email is already registered'
              : 'Registration failed'),
      });
    } else {
      this.auth.login(email, password).subscribe({
        next: done,
        error: (e) =>
          (this.error =
            e.status === 429
              ? 'Too many attempts, wait a few seconds'
              : 'Invalid email or password'),
      });
    }
  }
}