import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DecimalPipe } from '@angular/common';
import { BankingApiService } from '../../core/banking-api.service';
import { BankAccount, Customer } from '../../models/banking.models';

@Component({
  selector: 'app-accounts',
  standalone: true,
  imports: [FormsModule, DecimalPipe],
  templateUrl: './accounts.component.html'
})
export class AccountsComponent implements OnInit {
  accounts: BankAccount[] = [];
  customers: Customer[] = [];
  keyword = '';
  form: BankAccount = { type: 'CURRENT', balance: 0, customerId: 0, overDraft: 0, interestRate: 2.5 };

  constructor(private api: BankingApiService) {}

  ngOnInit() {
    this.load();
    this.api.getCustomers().subscribe(c => this.customers = c);
  }

  load() {
    this.api.getAccounts(this.keyword || undefined).subscribe(data => this.accounts = data);
  }

  save() {
    this.api.createAccount(this.form).subscribe(() => {
      this.form = { type: 'CURRENT', balance: 0, customerId: 0, overDraft: 0, interestRate: 2.5 };
      this.load();
    });
  }

  activate(id: number) {
    this.api.updateAccountStatus(id, 'ACTIVATED').subscribe(() => this.load());
  }

  suspend(id: number) {
    this.api.updateAccountStatus(id, 'SUSPENDED').subscribe(() => this.load());
  }

  remove(id: number) {
    if (confirm('Supprimer ce compte ?')) {
      this.api.deleteAccount(id).subscribe(() => this.load());
    }
  }
}
