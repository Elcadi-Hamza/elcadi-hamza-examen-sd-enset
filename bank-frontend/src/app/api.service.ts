import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

const BENEFICIARY_URL = 'http://localhost:8081';
const TRANSFER_URL = 'http://localhost:8082';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  listBeneficiaries() {
    return this.http.get<any[]>(`${BENEFICIARY_URL}/query/beneficiaries`);
  }
  createBeneficiary(b: any) {
    // the backend returns a plain string (the id), not JSON
    return this.http.post(`${BENEFICIARY_URL}/commands/beneficiaries`, b, { responseType: 'text' });
  }

  listTransfers() {
    return this.http.get<any[]>(`${TRANSFER_URL}/query/transfers`);
  }
  createTransfer(t: any) {
    return this.http.post(`${TRANSFER_URL}/commands/transfers`, t, { responseType: 'text' });
  }
  changeStatus(id: string, action: 'execute' | 'reject' | 'cancel') {
    return this.http.put(`${TRANSFER_URL}/commands/transfers/${id}/${action}`, null, { responseType: 'text' });
  }
}