import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { BankingApiService } from '../../core/banking-api.service';

@Component({
  selector: 'app-chat',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './chat.component.html',
  styleUrl: './chat.component.scss'
})
export class ChatComponent {
  message = '';
  history: { role: 'user' | 'bot'; text: string }[] = [];
  loading = false;

  constructor(private api: BankingApiService) {}

  send() {
    if (!this.message.trim() || this.loading) return;
    const userMsg = this.message.trim();
    this.history.push({ role: 'user', text: userMsg });
    this.message = '';
    this.loading = true;
    this.api.chat(userMsg).subscribe({
      next: res => {
        this.history.push({ role: 'bot', text: res.reply });
        this.loading = false;
      },
      error: err => {
        this.history.push({ role: 'bot', text: err.error?.message || 'Erreur chatbot' });
        this.loading = false;
      }
    });
  }
}
