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
}

export interface EntryReasonUpdateRequest {
  description: string;
  status: Status;
}

export interface EntryReasonQueryFilter {
  description?: string;
  status?: string;
}
