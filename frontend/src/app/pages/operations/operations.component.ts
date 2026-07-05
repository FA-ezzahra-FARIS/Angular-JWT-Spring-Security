import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DecimalPipe, DatePipe } from '@angular/common';
import { BankingApiService } from '../../core/banking-api.service';
import { AccountOperation, BankAccount } from '../../models/banking.models';

@Component({
  selector: 'app-operations',
  standalone: true,
  imports: [FormsModule, DecimalPipe, DatePipe],
  templateUrl: './operations.component.html'
})
export class OperationsComponent implements OnInit {
  accounts: BankAccount[] = [];
  operations: AccountOperation[] = [];
  selectedAccountId = 0;
  form: AccountOperation = { amount: 0, type: 'CREDIT', bankAccountId: 0, description: '' };
  message = '';

  constructor(private api: BankingApiService) {}

  ngOnInit() {
    this.api.getAccounts().subscribe(a => {
      this.accounts = a.filter(x => x.status === 'ACTIVATED');
      if (this.accounts.length) {
        this.selectedAccountId = this.accounts[0].id!;
        this.loadOperations();
      }
    });
  }

  loadOperations() {
    if (!this.selectedAccountId) return;
    this.form.bankAccountId = this.selectedAccountId;
    this.api.getOperations(this.selectedAccountId).subscribe(ops => this.operations = ops);
  }

  save() {
    this.form.bankAccountId = this.selectedAccountId;
    this.api.createOperation(this.form).subscribe({
      next: () => {
        this.form = { amount: 0, type: 'CREDIT', bankAccountId: this.selectedAccountId, description: '' };
        this.loadOperations();
        this.message = 'Operation enregistree';
      },
      error: err => this.message = err.error?.message || 'Erreur'
    });
  }
}
