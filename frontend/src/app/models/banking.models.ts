export interface Customer {
  id?: number;
  name: string;
  email: string;
  createdBy?: string;
}

export interface BankAccount {
  id?: number;
  accountId?: string;
  balance: number;
  status?: string;
  customerId: number;
  customerName?: string;
  type: string;
  overDraft?: number;
  interestRate?: number;
  createdBy?: string;
}

export interface AccountOperation {
  id?: number;
  operationDate?: string;
  amount: number;
  type: 'DEBIT' | 'CREDIT';
  description?: string;
  bankAccountId: number;
  createdBy?: string;
}

export interface User {
  id?: number;
  username: string;
  password?: string;
  email: string;
  roles?: string[];
  enabled: boolean;
}

export interface DashboardStats {
  totalCustomers: number;
  totalAccounts: number;
  totalOperations: number;
  totalBalance: number;
  debitCount: number;
  creditCount: number;
  accountsByType: { label: string; value: number }[];
  operationsByMonth: { month: string; count: number }[];
}

export interface AuthResponse {
  token: string;
  username: string;
  roles: string[];
}
