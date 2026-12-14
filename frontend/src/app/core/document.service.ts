import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface DocumentItem {
  id: number;
  title: string;
  description: string | null;
  status: 'DRAFT' | 'PUBLISHED' | 'ARCHIVED';
  createdAt: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface CreateDocumentPayload {
  title: string;
  description: string;
}

@Injectable({ providedIn: 'root' })
export class DocumentService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/documents';

  list(query = '', page = 0, size = 10): Observable<PageResponse<DocumentItem>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size);

    if (query.trim()) {
      params = params.set('query', query.trim());
    }

    return this.http.get<PageResponse<DocumentItem>>(this.baseUrl, { params });
  }

  create(payload: CreateDocumentPayload): Observable<DocumentItem> {
    return this.http.post<DocumentItem>(this.baseUrl, payload);
  }

  downloadPdf(id: number): Observable<Blob> {
    return this.http.get(`${this.baseUrl}/${id}/pdf`, { responseType: 'blob' });
  }
}