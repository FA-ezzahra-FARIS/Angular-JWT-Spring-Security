import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { BankingApiService } from '../../core/banking-api.service';
import { Customer } from '../../models/banking.models';

@Component({
  selector: 'app-customers',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './customers.component.html'
})
export class CustomersComponent implements OnInit {
  customers: Customer[] = [];
  keyword = '';
  form: Customer = { name: '', email: '' };
  editingId: number | null = null;
  message = '';

  constructor(private api: BankingApiService) {}

  ngOnInit() { this.load(); }

  load() {
    this.api.getCustomers(this.keyword || undefined).subscribe(data => this.customers = data);
  }

  save() {
    const req = this.editingId
      ? this.api.updateCustomer(this.editingId, this.form)
      : this.api.createCustomer(this.form);
    req.subscribe({
      next: () => { this.resetForm(); this.load(); this.message = 'Client enregistre'; },
      error: err => this.message = err.error?.message || 'Erreur'
    });
  }

  edit(c: Customer) {
    this.editingId = c.id!;
    this.form = { name: c.name, email: c.email };
  }

  remove(id: number) {
    if (confirm('Supprimer ce client ?')) {
      this.api.deleteCustomer(id).subscribe(() => this.load());
    }
  }

  resetForm() {
    this.form = { name: '', email: '' };
    this.editingId = null;
  }
}
