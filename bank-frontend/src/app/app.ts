import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from './api.service';

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  template: `
    <header>
      <h1>Bank POC</h1>
      <nav>
        <button [class.active]="tab() === 'ben'" (click)="tab.set('ben')">Beneficiaries</button>
        <button [class.active]="tab() === 'tr'" (click)="tab.set('tr')">Transfers</button>
      </nav>
    </header>

    @if (message()) {
      <div class="msg" [class.error]="isError()">{{ message() }}</div>
    }

    @if (tab() === 'ben') {
      <section>
        <h2>New beneficiary</h2>
        <form (ngSubmit)="addBeneficiary()">
          <input name="nom" [(ngModel)]="ben.nom" placeholder="Last name" required />
          <input name="prenom" [(ngModel)]="ben.prenom" placeholder="First name" required />
          <input name="rib" [(ngModel)]="ben.rib" placeholder="RIB (24 digits)" required />
          <select name="type" [(ngModel)]="ben.type">
            <option value="PHYSIQUE">PHYSIQUE</option>
            <option value="MORALE">MORALE</option>
          </select>
          <button type="submit">Add</button>
        </form>

        <h2>Beneficiaries</h2>
        <table>
          <tr><th>Name</th><th>RIB</th><th>Type</th></tr>
          @for (b of beneficiaries(); track b.id) {
            <tr><td>{{ b.nom }} {{ b.prenom }}</td><td>{{ b.rib }}</td><td>{{ b.type }}</td></tr>
          }
        </table>
      </section>
    }

    @if (tab() === 'tr') {
      <section>
        <h2>New transfer</h2>
        <form (ngSubmit)="addTransfer()">
          <select name="beneficiaryId" [(ngModel)]="tr.beneficiaryId" required>
            <option value="" disabled>Choose a beneficiary</option>
            @for (b of beneficiaries(); track b.id) {
              <option [value]="b.id">{{ b.nom }} {{ b.prenom }}</option>
            }
          </select>
          <input name="sourceRib" [(ngModel)]="tr.sourceRib" placeholder="Debited account RIB" required />
          <input name="amount" type="number" [(ngModel)]="tr.amount" placeholder="Amount (DH)" required />
          <input name="description" [(ngModel)]="tr.description" placeholder="Description" />
          <select name="type" [(ngModel)]="tr.type">
            <option value="NORMAL">NORMAL</option>
            <option value="INSTANTANE">INSTANTANE</option>
          </select>
          <button type="submit">Send</button>
        </form>

        <h2>Transfers</h2>
        <table>
          <tr><th>Beneficiary</th><th>Amount</th><th>Description</th><th>Type</th><th>Status</th><th>Actions</th></tr>
          @for (t of transfers(); track t.id) {
            <tr>
              <td>{{ beneficiaryName(t.beneficiaryId) }}</td>
              <td>{{ t.amount }} DH</td>
              <td>{{ t.description }}</td>
              <td>{{ t.type }}</td>
              <td><span class="badge {{ t.status }}">{{ t.status }}</span></td>
              <td>
                <button (click)="change(t.id, 'execute')">Execute</button>
                <button (click)="change(t.id, 'reject')">Reject</button>
                <button (click)="change(t.id, 'cancel')">Cancel</button>
              </td>
            </tr>
          }
        </table>
      </section>
    }
  `,
  styles: `
    :host { display: block; font-family: system-ui, sans-serif; max-width: 960px; margin: 0 auto; padding: 16px; }
    header { display: flex; justify-content: space-between; align-items: center; }
    nav button { margin-left: 8px; }
    nav button.active { background: #1f3a68; color: #fff; }
    form { display: flex; gap: 8px; flex-wrap: wrap; margin-bottom: 24px; }
    input, select, button { padding: 8px; }
    table { width: 100%; border-collapse: collapse; }
    th, td { border-bottom: 1px solid #ddd; padding: 8px; text-align: left; }
    td button { margin-right: 4px; }
    .msg { padding: 10px; background: #e6f4ea; margin: 12px 0; border-radius: 4px; }
    .msg.error { background: #fdeaea; color: #a00; }
    .badge { padding: 2px 8px; border-radius: 10px; font-size: 12px; background: #eee; }
    .badge.EXECUTED { background: #c8f0d2; }
    .badge.REJECTED { background: #f7c9c9; }
    .badge.CANCELED { background: #ddd; }
    .badge.PENDING { background: #fff2b8; }
  `
})
export class App {
  private api = inject(ApiService);

  tab = signal<'ben' | 'tr'>('ben');
  beneficiaries = signal<any[]>([]);
  transfers = signal<any[]>([]);
  message = signal('');
  isError = signal(false);

  ben: any = { nom: '', prenom: '', rib: '', type: 'PHYSIQUE' };
  tr: any = { beneficiaryId: '', sourceRib: '', amount: null, description: '', type: 'NORMAL' };

  constructor() {
    this.refresh();
  }

  refresh() {
    this.api.listBeneficiaries().subscribe({
      next: d => this.beneficiaries.set(d),
      error: e => this.fail(e)
    });
    this.api.listTransfers().subscribe({
      next: d => this.transfers.set(d),
      error: e => this.fail(e)
    });
  }

  beneficiaryName(id: string) {
    const b = this.beneficiaries().find(x => x.id === id);
    return b ? `${b.nom} ${b.prenom}` : id;
  }

  addBeneficiary() {
    this.api.createBeneficiary(this.ben).subscribe({
      next: () => {
        this.ok('Beneficiary created');
        this.ben = { nom: '', prenom: '', rib: '', type: 'PHYSIQUE' };
        this.refreshLater();
      },
      error: e => this.fail(e)
    });
  }

  addTransfer() {
    this.api.createTransfer(this.tr).subscribe({
      next: () => {
        this.ok('Transfer created (PENDING)');
        this.tr = { beneficiaryId: '', sourceRib: '', amount: null, description: '', type: 'NORMAL' };
        this.refreshLater();
      },
      error: e => this.fail(e)
    });
  }

  change(id: string, action: 'execute' | 'reject' | 'cancel') {
    this.api.changeStatus(id, action).subscribe({
      next: () => {
        this.ok(`Transfer: ${action} OK`);
        this.refreshLater();
      },
      error: e => this.fail(e)
    });
  }

  // the read model is updated asynchronously by the event handler
  private refreshLater() {
    setTimeout(() => this.refresh(), 500);
  }

  private ok(text: string) {
    this.isError.set(false);
    this.message.set(text);
  }

  private fail(e: any) {
    this.isError.set(true);
    let text = 'Error';
    try {
      const body = typeof e.error === 'string' ? JSON.parse(e.error) : e.error;
      text = body?.message || e.message;
    } catch {
      text = e.message;
    }
    this.message.set(text);
  }
}