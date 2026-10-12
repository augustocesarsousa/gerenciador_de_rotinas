export type OperationType = 'CREDIT' | 'DEBIT';
export type FinancialEntryStatus = 'CONFIRMED' | 'CANCELLED';

export interface FinancialEntryResponse {
  id: number;
  operationType: OperationType;
  operationTypeDescription?: string;
  bankAccountId: number;
  bankAccountDescription?: string;
  personId: number;
  personName?: string;
  paymentMethodId: number;
  paymentMethodDescription?: string;
  entryTypeId: number;
  entryTypeDescription?: string;
  entryReasonId: number;
  entryReasonDescription?: string;
  projectId?: number;
  projectDescription?: string;
  amount: number;
  paymentDate: string;
  competenceDate: string;
  documentNumber?: string;
  description?: string;
  status: FinancialEntryStatus;
  statusDescription?: string;
  createdAt?: string;
  updatedAt?: string;
  userIdEdit?: number;
}

export interface FinancialEntryCreateRequest {
  operationType: OperationType;
  bankAccountId: number;
  personId: number;
  paymentMethodId: number;
  entryTypeId: number;
  entryReasonId: number;
  projectId?: number | null;
  amount: number;
  paymentDate: string;
  competenceDate: string;
  documentNumber?: string | null;
  description?: string | null;
  userIdEdit?: number;
}

export interface FinancialEntryUpdateRequest {
  operationType: OperationType;
  bankAccountId: number;
  personId: number;
  paymentMethodId: number;
  entryTypeId: number;
  entryReasonId: number;
  projectId?: number | null;
  amount: number;
  paymentDate: string;
  competenceDate: string;
  documentNumber?: string | null;
  description?: string | null;
  userIdEdit?: number;
}

export interface FinancialEntryQueryFilter {
  startDate?: string;
  endDate?: string;
  bankAccountId?: number;
  operationType?: string;
  entryTypeId?: number;
  entryReasonId?: number;
  projectId?: number;
  status?: string;
}
