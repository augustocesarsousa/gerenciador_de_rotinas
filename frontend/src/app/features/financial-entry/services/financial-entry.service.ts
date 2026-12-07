import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { IPage } from '../../../shared/interfaces/page.interface';
import {
  FinancialEntryCreateRequest,
  FinancialEntryQueryFilter,
  FinancialEntryResponse,
  FinancialEntryUpdateRequest,
} from '../models/financial-entry.model';

@Injectable({
  providedIn: 'root',
})
export class FinancialEntryService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.API_URL}/financial-entries`;

  findAll(
    filter: FinancialEntryQueryFilter = {},
    page: number = 0,
    size: number = 10
  ): Observable<IPage<FinancialEntryResponse>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (filter.startDate) {
      params = params.set('startDate', filter.startDate);
    }
    if (filter.endDate) {
      params = params.set('endDate', filter.endDate);
    }
    if (filter.bankAccountId) {
      params = params.set('bankAccountId', filter.bankAccountId.toString());
    }
    if (filter.operationType) {
      params = params.set('operationType', filter.operationType);
    }
    if (filter.entryTypeId) {
      params = params.set('entryTypeId', filter.entryTypeId.toString());
    }
    if (filter.entryReasonId) {
      params = params.set('entryReasonId', filter.entryReasonId.toString());
    }
    if (filter.projectId) {
      params = params.set('projectId', filter.projectId.toString());
    }
    if (filter.status) {
      params = params.set('status', filter.status);
    }

    return this.http.get<IPage<FinancialEntryResponse>>(this.baseUrl, { params });
  }

  findById(id: number): Observable<FinancialEntryResponse> {
    return this.http.get<FinancialEntryResponse>(`${this.baseUrl}/${id}`);
  }

  create(financialEntry: FinancialEntryCreateRequest): Observable<FinancialEntryResponse> {
    return this.http.post<FinancialEntryResponse>(this.baseUrl, financialEntry);
  }

  update(id: number, financialEntry: FinancialEntryUpdateRequest): Observable<FinancialEntryResponse> {
    return this.http.put<FinancialEntryResponse>(`${this.baseUrl}/${id}`, financialEntry);
  }

  cancel(id: number, userIdEdit?: number): Observable<FinancialEntryResponse> {
    let params = new HttpParams();
    if (userIdEdit) {
      params = params.set('userIdEdit', userIdEdit.toString());
    }
    return this.http.patch<FinancialEntryResponse>(`${this.baseUrl}/${id}/cancel`, null, { params });
  }
}
