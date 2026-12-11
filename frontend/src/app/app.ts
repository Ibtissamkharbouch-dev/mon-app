import { Component, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-root',
  template: `
    <main class="min-h-screen bg-slate-50 flex items-center justify-center p-6">
      <div class="bg-white shadow-sm border border-slate-200 rounded-xl p-6 max-w-md w-full space-y-4">
        <h1 class="text-xl font-semibold text-slate-900">MonApp — Walking Skeleton</h1>
        <p class="text-sm text-slate-600">
          Test du flux complet Angular → Proxy → Spring Boot → OpenPDF.
        </p>

        <button
          (click)="downloadPdf()"
          [disabled]="isDownloading()"
          class="w-full px-4 py-2 rounded-lg bg-indigo-600 text-white text-sm font-medium hover:bg-indigo-700 disabled:opacity-50 cursor-pointer">
          {{ isDownloading() ? 'Génération en cours...' : 'Télécharger le PDF de test' }}
        </button>

        @if (errorMessage()) {
          <p class="text-sm text-red-600">{{ errorMessage() }}</p>
        }
      </div>
    </main>
  `,
})
export class App {
  private readonly http = inject(HttpClient);

  protected readonly isDownloading = signal(false);
  protected readonly errorMessage = signal<string | null>(null);

  protected downloadPdf(): void {
    this.isDownloading.set(true);
    this.errorMessage.set(null);

    this.http
      .get('/api/documents/sample-pdf', { responseType: 'blob' })
      .subscribe({
        next: (blob) => {
          const url = window.URL.createObjectURL(blob);
          const link = document.createElement('a');
          link.href = url;
          link.download = 'sample.pdf';
          link.click();
          window.URL.revokeObjectURL(url);
          this.isDownloading.set(false);
        },
        error: () => {
          this.errorMessage.set('Impossible de générer le PDF. Vérifie que le backend tourne sur le port 8080.');
          this.isDownloading.set(false);
        },
      });
  }
}