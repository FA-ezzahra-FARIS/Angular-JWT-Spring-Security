import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { BankingApiService } from '../../core/banking-api.service';
import { User } from '../../models/banking.models';

@Component({
  selector: 'app-users',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './users.component.html'
})
export class UsersComponent implements OnInit {
  users: User[] = [];
  form: User = { username: '', password: '', email: '', enabled: true, roles: ['USER'] };

  constructor(private api: BankingApiService) {}

  ngOnInit() { this.load(); }

  load() { this.api.getUsers().subscribe(u => this.users = u); }

  save() {
    this.api.createUser(this.form).subscribe(() => {
      this.form = { username: '', password: '', email: '', enabled: true, roles: ['USER'] };
      this.load();
    });
  }

  toggleEnabled(user: User) {
    this.api.updateUser(user.id!, { ...user, enabled: !user.enabled }).subscribe(() => this.load());
  }

  remove(id: number) {
    if (confirm('Supprimer cet utilisateur ?')) {
      this.api.deleteUser(id).subscribe(() => this.load());
    }
  }
}
