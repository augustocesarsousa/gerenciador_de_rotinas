export type Status = 'ACTIVE' | 'INACTIVE';

export interface EntryTypeResponse {
  id: number;
  description: string;
  status: Status;
  createdAt?: string;
  updatedAt?: string;
  userIdEdit?: number;
}

export interface EntryTypeCreateRequest {
  description: string;
  userIdEdit: number;
}

export interface EntryTypeUpdateRequest {
  description: string;
  status: Status;
  userIdEdit: number;
}

export interface EntryTypeQueryFilter {
  description?: string;
  status?: string;
}
