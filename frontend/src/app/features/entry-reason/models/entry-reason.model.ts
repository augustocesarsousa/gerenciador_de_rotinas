export type Status = 'ACTIVE' | 'INACTIVE';

export interface EntryReasonResponse {
  id: number;
  description: string;
  status: Status;
  createdAt?: string;
  updatedAt?: string;
  userIdEdit?: number;
}

export interface EntryReasonCreateRequest {
  description: string;
  userIdEdit: number;
}

export interface EntryReasonUpdateRequest {
  description: string;
  status: Status;
  userIdEdit: number;
}

export interface EntryReasonQueryFilter {
  description?: string;
  status?: string;
}
