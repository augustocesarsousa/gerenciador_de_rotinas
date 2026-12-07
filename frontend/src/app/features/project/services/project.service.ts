import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { IPage } from '../../../shared/interfaces/page.interface';
import {
  ProjectCreateRequest,
  ProjectQueryFilter,
  ProjectResponse,
  ProjectUpdateRequest,
} from '../models/project.model';

@Injectable({
  providedIn: 'root',
})
export class ProjectService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.API_URL}/projects`;

  findAll(
    filter: ProjectQueryFilter = {},
    page: number = 0,
    size: number = 10
  ): Observable<IPage<ProjectResponse>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (filter.description?.trim()) {
      params = params.set('description', filter.description.trim());
    }
    if (filter.status) {
      params = params.set('status', filter.status);
    }

    return this.http.get<IPage<ProjectResponse>>(this.baseUrl, { params });
  }

  findActive(): Observable<ProjectResponse[]> {
    return this.http.get<ProjectResponse[]>(`${this.baseUrl}/active`);
  }

  findById(id: number): Observable<ProjectResponse> {
    return this.http.get<ProjectResponse>(`${this.baseUrl}/${id}`);
  }

  create(project: ProjectCreateRequest): Observable<ProjectResponse> {
    return this.http.post<ProjectResponse>(this.baseUrl, project);
  }

  update(id: number, project: ProjectUpdateRequest): Observable<ProjectResponse> {
    return this.http.put<ProjectResponse>(`${this.baseUrl}/${id}`, project);
  }

  toggleStatus(id: number, userIdEdit?: number): Observable<ProjectResponse> {
    let params = new HttpParams();
    if (userIdEdit) {
      params = params.set('userIdEdit', userIdEdit.toString());
    }
    return this.http.patch<ProjectResponse>(`${this.baseUrl}/${id}/toggle-status`, null, { params });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
