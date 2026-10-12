import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { IPage } from '../../../shared/interfaces/page.interface';
import {
  EntryTypeCreateRequest,
  EntryTypeQueryFilter,
  EntryTypeResponse,
  EntryTypeUpdateRequest,
} from '../models/entry-type.model';

@Injectable({
  providedIn: 'root',
})
export class EntryTypeService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.API_URL}/entry-types`;

  findAll(
    filter: EntryTypeQueryFilter = {},
    page: number = 0,
    size: number = 10
  ): Observable<IPage<EntryTypeResponse>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (filter.description?.trim()) {
      params = params.set('description', filter.description.trim());
    }
    if (filter.status) {
      params = params.set('status', filter.status);
    }

    return this.http.get<IPage<EntryTypeResponse>>(this.baseUrl, { params });
  }

  findActive(): Observable<EntryTypeResponse[]> {
    return this.http.get<EntryTypeResponse[]>(`${this.baseUrl}/active`);
  }

  findById(id: number): Observable<EntryTypeResponse> {
    return this.http.get<EntryTypeResponse>(`${this.baseUrl}/${id}`);
  }

  create(entryType: EntryTypeCreateRequest): Observable<EntryTypeResponse> {
    return this.http.post<EntryTypeResponse>(this.baseUrl, entryType);
  }

  update(id: number, entryType: EntryTypeUpdateRequest): Observable<EntryTypeResponse> {
    return this.http.put<EntryTypeResponse>(`${this.baseUrl}/${id}`, entryType);
  }

  toggleStatus(id: number, userIdEdit?: number): Observable<EntryTypeResponse> {
    let params = new HttpParams();
    if (userIdEdit) {
      params = params.set('userIdEdit', userIdEdit.toString());
    }
    return this.http.patch<EntryTypeResponse>(`${this.baseUrl}/${id}/toggle-status`, null, { params });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
