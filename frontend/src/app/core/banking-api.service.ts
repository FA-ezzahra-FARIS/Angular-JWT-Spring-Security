import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import {
  AccountOperation,
  BankAccount,
  Customer,
  DashboardStats,
  User
} from '../models/banking.models';

@Injectable({ providedIn: 'root' })
export class BankingApiService {
  constructor(private http: HttpClient) {}

  getCustomers(keyword?: string) {
    return this.http.get<Customer[]>(`${environment.apiUrl}/customers`, { params: keyword ? { keyword } : {} });
  }

  createCustomer(customer: Customer) {
    return this.http.post<Customer>(`${environment.apiUrl}/customers`, customer);
  }

  updateCustomer(id: number, customer: Customer) {
    return this.http.put<Customer>(`${environment.apiUrl}/customers/${id}`, customer);
  }

  deleteCustomer(id: number) {
    return this.http.delete(`${environment.apiUrl}/customers/${id}`);
  }

  getAccounts(keyword?: string, customerId?: number) {
    const params: Record<string, string> = {};
    if (keyword) params['keyword'] = keyword;
    if (customerId) params['customerId'] = String(customerId);
    return this.http.get<BankAccount[]>(`${environment.apiUrl}/accounts`, { params });
  }

  createAccount(account: BankAccount) {
    return this.http.post<BankAccount>(`${environment.apiUrl}/accounts`, account);
  }

  updateAccountStatus(id: number, status: string) {
    return this.http.patch<BankAccount>(`${environment.apiUrl}/accounts/${id}/status`, null, { params: { status } });
  }

  deleteAccount(id: number) {
    return this.http.delete(`${environment.apiUrl}/accounts/${id}`);
  }

  getOperations(accountId: number) {
    return this.http.get<AccountOperation[]>(`${environment.apiUrl}/operations/account/${accountId}`);
  }

  createOperation(operation: AccountOperation) {
    return this.http.post<AccountOperation>(`${environment.apiUrl}/operations`, operation);
  }

  getDashboardStats() {
    return this.http.get<DashboardStats>(`${environment.apiUrl}/dashboard/stats`);
  }

  chat(message: string) {
    return this.http.post<{ reply: string }>(`${environment.apiUrl}/chat`, { message });
  }

  getUsers() {
    return this.http.get<User[]>(`${environment.apiUrl}/users`);
  }

  createUser(user: User) {
    return this.http.post<User>(`${environment.apiUrl}/users`, user);
  }

  updateUser(id: number, user: User) {
    return this.http.put<User>(`${environment.apiUrl}/users/${id}`, user);
  }

  deleteUser(id: number) {
    return this.http.delete(`${environment.apiUrl}/users/${id}`);
  }
}
