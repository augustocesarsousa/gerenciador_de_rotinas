export type Status = 'ACTIVE' | 'INACTIVE';

export interface PaymentMethodResponse {
  id: number;
  description: string;
  status: Status;
  createdAt?: string;
  updatedAt?: string;
  userIdEdit?: number;
}

export interface PaymentMethodCreateRequest {
  description: string;
}

export interface PaymentMethodUpdateRequest {
  description: string;
  status: Status;
}

export interface PaymentMethodQueryFilter {
  description?: string;
  status?: string;
}
