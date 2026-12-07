import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { IPage } from '../../../shared/interfaces/page.interface';
import {
  PaymentMethodCreateRequest,
  PaymentMethodQueryFilter,
  PaymentMethodResponse,
  PaymentMethodUpdateRequest,
} from '../models/payment-method.model';

@Injectable({
  providedIn: 'root',
})
export class PaymentMethodService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.API_URL}/payment-methods`;

  findAll(
    filter: PaymentMethodQueryFilter = {},
    page: number = 0,
    size: number = 10
  ): Observable<IPage<PaymentMethodResponse>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (filter.description?.trim()) {
      params = params.set('description', filter.description.trim());
    }
    if (filter.status) {
      params = params.set('status', filter.status);
    }

    return this.http.get<IPage<PaymentMethodResponse>>(this.baseUrl, { params });
  }

  findActive(): Observable<PaymentMethodResponse[]> {
    return this.http.get<PaymentMethodResponse[]>(`${this.baseUrl}/active`);
  }

  findById(id: number): Observable<PaymentMethodResponse> {
    return this.http.get<PaymentMethodResponse>(`${this.baseUrl}/${id}`);
  }

  create(paymentMethod: PaymentMethodCreateRequest): Observable<PaymentMethodResponse> {
    return this.http.post<PaymentMethodResponse>(this.baseUrl, paymentMethod);
  }

  update(id: number, paymentMethod: PaymentMethodUpdateRequest): Observable<PaymentMethodResponse> {
    return this.http.put<PaymentMethodResponse>(`${this.baseUrl}/${id}`, paymentMethod);
  }

  toggleStatus(id: number, userIdEdit?: number): Observable<PaymentMethodResponse> {
    let params = new HttpParams();
    if (userIdEdit) {
      params = params.set('userIdEdit', userIdEdit.toString());
    }
    return this.http.patch<PaymentMethodResponse>(`${this.baseUrl}/${id}/toggle-status`, null, { params });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
