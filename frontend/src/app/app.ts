import { Component, inject } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  template: `
    @if (authService.isAuthenticated()) {
      <nav class="bg-white border-b border-slate-200 px-6 py-3 flex items-center justify-between">
        <span class="font-semibold text-slate-900">MonApp</span>
        <button
          (click)="logout()"
          class="text-sm text-slate-600 hover:text-red-600 cursor-pointer">
          Déconnexion
        </button>
      </nav>
    }
    <router-outlet />
  `,
})
export class App {
  protected readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  protected logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}