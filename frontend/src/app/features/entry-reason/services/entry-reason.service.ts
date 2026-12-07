import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { IPage } from '../../../shared/interfaces/page.interface';
import {
  EntryReasonCreateRequest,
  EntryReasonQueryFilter,
  EntryReasonResponse,
  EntryReasonUpdateRequest,
} from '../models/entry-reason.model';

@Injectable({
  providedIn: 'root',
})
export class EntryReasonService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.API_URL}/entry-reasons`;

  findAll(
    filter: EntryReasonQueryFilter = {},
    page: number = 0,
    size: number = 10
  ): Observable<IPage<EntryReasonResponse>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (filter.description?.trim()) {
      params = params.set('description', filter.description.trim());
    }
    if (filter.status) {
      params = params.set('status', filter.status);
    }

    return this.http.get<IPage<EntryReasonResponse>>(this.baseUrl, { params });
  }

  findActive(): Observable<EntryReasonResponse[]> {
    return this.http.get<EntryReasonResponse[]>(`${this.baseUrl}/active`);
  }

  findById(id: number): Observable<EntryReasonResponse> {
    return this.http.get<EntryReasonResponse>(`${this.baseUrl}/${id}`);
  }

  create(entryReason: EntryReasonCreateRequest): Observable<EntryReasonResponse> {
    return this.http.post<EntryReasonResponse>(this.baseUrl, entryReason);
  }

  update(id: number, entryReason: EntryReasonUpdateRequest): Observable<EntryReasonResponse> {
    return this.http.put<EntryReasonResponse>(`${this.baseUrl}/${id}`, entryReason);
  }

  toggleStatus(id: number, userIdEdit?: number): Observable<EntryReasonResponse> {
    let params = new HttpParams();
    if (userIdEdit) {
      params = params.set('userIdEdit', userIdEdit.toString());
    }
    return this.http.patch<EntryReasonResponse>(`${this.baseUrl}/${id}/toggle-status`, null, { params });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
