import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { DocumentItem, DocumentService } from '../../core/document.service';
import { extractErrorMessage } from '../../core/api-error.model';

@Component({
  selector: 'app-documents',
  imports: [ReactiveFormsModule, DatePipe],
  template: `
    <main class="min-h-screen bg-slate-50 py-10 px-4">
      <div class="max-w-3xl mx-auto space-y-6">
        <header class="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div>
            <h1 class="text-2xl font-bold text-slate-900">Documents</h1>
            <p class="text-sm text-slate-500">{{ totalElements() }} document(s) trouvé(s)</p>
          </div>

          <!-- Barre de recherche -->
          <div class="flex gap-2">
            <input
              type="search"
              [value]="searchQuery()"
              (input)="onSearchInput($event)"
              placeholder="Rechercher par titre..."
              class="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500" />
          </div>
        </header>

        <!-- Formulaire de création -->
        <form
          [formGroup]="form"
          (ngSubmit)="onSubmit()"
          class="bg-white border border-slate-200 rounded-xl p-5 shadow-xs space-y-4">
          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1">Titre</label>
            <input
              type="text"
              formControlName="title"
              placeholder="Ex: Rapport d'audit Q4"
              class="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500" />
          </div>

          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1">Description</label>
            <textarea
              rows="2"
              formControlName="description"
              placeholder="Résumé optionnel..."
              class="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"></textarea>
          </div>

          @if (errorMessage()) {
            <p class="text-sm text-red-600">{{ errorMessage() }}</p>
          }

          <button
            type="submit"
            [disabled]="form.invalid || isSubmitting()"
            class="px-4 py-2 rounded-lg bg-indigo-600 text-white text-sm font-medium hover:bg-indigo-700 disabled:opacity-50 cursor-pointer">
            {{ isSubmitting() ? 'Enregistrement...' : 'Créer le document' }}
          </button>
        </form>

        <!-- Liste paginée -->
        <section class="space-y-3">
          @if (isLoading()) {
            <p class="text-sm text-slate-500">Chargement...</p>
          } @else if (documents().length === 0) {
            <div class="bg-white border border-dashed border-slate-300 rounded-xl p-8 text-center text-sm text-slate-500">
              Aucun document ne correspond à ta recherche.
            </div>
          } @else {
            @for (doc of documents(); track doc.id) {
              <article class="bg-white border border-slate-200 rounded-xl p-4 flex items-center justify-between gap-4">
                <div class="min-w-0">
                  <div class="flex items-center gap-2">
                    <h2 class="font-semibold text-slate-900 truncate">{{ doc.title }}</h2>
                    <span class="text-xs px-2 py-0.5 rounded-full bg-slate-100 text-slate-600 font-medium">
                      {{ doc.status }}
                    </span>
                  </div>
                  @if (doc.description) {
                    <p class="text-sm text-slate-600 mt-1">{{ doc.description }}</p>
                  }
                  <p class="text-xs text-slate-400 mt-1">{{ doc.createdAt | date: 'short' }}</p>
                </div>

                <button
                  type="button"
                  (click)="downloadPdf(doc.id)"
                  class="shrink-0 px-3 py-1.5 rounded-lg border border-indigo-200 text-indigo-700 text-sm font-medium hover:bg-indigo-50 cursor-pointer">
                  PDF
                </button>
              </article>
            }

            <!-- Contrôles de pagination -->
            @if (totalPages() > 1) {
              <div class="flex items-center justify-between pt-2">
                <button
                  type="button"
                  (click)="goToPage(currentPage() - 1)"
                  [disabled]="isFirstPage()"
                  class="px-3 py-1.5 rounded-lg border border-slate-300 bg-white text-sm text-slate-700 hover:bg-slate-50 disabled:opacity-40 cursor-pointer">
                  Précédent
                </button>

                <span class="text-sm text-slate-600">
                  Page {{ currentPage() + 1 }} / {{ totalPages() }}
                </span>

                <button
                  type="button"
                  (click)="goToPage(currentPage() + 1)"
                  [disabled]="isLastPage()"
                  class="px-3 py-1.5 rounded-lg border border-slate-300 bg-white text-sm text-slate-700 hover:bg-slate-50 disabled:opacity-40 cursor-pointer">
                  Suivant
                </button>
              </div>
            }
          }
        </section>
      </div>
    </main>
  `,
})
export class DocumentsComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly documentService = inject(DocumentService);

  protected readonly documents = signal<DocumentItem[]>([]);
  protected readonly searchQuery = signal('');
  protected readonly currentPage = signal(0);
  protected readonly pageSize = 5;
  protected readonly totalElements = signal(0);
  protected readonly totalPages = signal(0);
  protected readonly isFirstPage = signal(true);
  protected readonly isLastPage = signal(true);

  protected readonly isLoading = signal(false);
  protected readonly isSubmitting = signal(false);
  protected readonly errorMessage = signal<string | null>(null);

  protected readonly form = this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.maxLength(255)]],
    description: ['', [Validators.maxLength(2000)]],
  });

  ngOnInit(): void {
    this.loadDocuments();
  }

  protected loadDocuments(): void {
    this.isLoading.set(true);
    this.documentService
      .list(this.searchQuery(), this.currentPage(), this.pageSize)
      .subscribe({
        next: (response) => {
          this.documents.set(response.content);
          this.totalElements.set(response.totalElements);
          this.totalPages.set(response.totalPages);
          this.isFirstPage.set(response.first);
          this.isLastPage.set(response.last);
          this.isLoading.set(false);
        },
        error: (err) => {
          this.errorMessage.set(extractErrorMessage(err, 'Impossible de charger les documents.'));
          this.isLoading.set(false);
        },
      });
  }

  protected onSearchInput(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.searchQuery.set(value);
    this.currentPage.set(0);
    this.loadDocuments();
  }

  protected goToPage(page: number): void {
    if (page < 0 || page >= this.totalPages()) return;
    this.currentPage.set(page);
    this.loadDocuments();
  }

  protected onSubmit(): void {
    if (this.form.invalid) return;

    this.isSubmitting.set(true);
    this.errorMessage.set(null);

    this.documentService.create(this.form.getRawValue()).subscribe({
      next: () => {
        this.form.reset();
        this.isSubmitting.set(false);
        this.currentPage.set(0);
        this.loadDocuments();
      },
      error: (err) => {
        this.errorMessage.set(extractErrorMessage(err, 'Erreur lors de la création du document.'));
        this.isSubmitting.set(false);
      },
    });
  }

  protected downloadPdf(id: number): void {
    this.documentService.downloadPdf(id).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `document-${id}.pdf`;
        link.click();
        window.URL.revokeObjectURL(url);
      },
      error: (err) => this.errorMessage.set(extractErrorMessage(err, 'Erreur lors du téléchargement du PDF.')),
    });
  }
}