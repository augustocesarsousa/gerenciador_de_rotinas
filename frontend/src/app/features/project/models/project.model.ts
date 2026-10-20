export type Status = 'ACTIVE' | 'INACTIVE';

export interface ProjectResponse {
  id: number;
  description: string;
  status: Status;
  createdAt?: string;
  updatedAt?: string;
  userIdEdit?: number;
}

export interface ProjectCreateRequest {
  description: string;
  userIdEdit: number;
}

export interface ProjectUpdateRequest {
  description: string;
  status: Status;
  userIdEdit: number;
}

export interface ProjectQueryFilter {
  description?: string;
  status?: string;
}
