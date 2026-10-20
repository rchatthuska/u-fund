import { HttpClient, HttpHeaders } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { Need } from '../needs';

@Service()
export class BasketService {
  private http: HttpClient = inject(HttpClient);

  private httpOptions = {
    headers: new HttpHeaders({
      'Content-Type': 'application/json',
    }),
  };

  // Authorization is handled by the interceptor

  getNeeds(): Observable<Need[]> {
    return this.http.get<Need[]>(`http://localhost:8080/basket`);
  }

  getNeed(id: number): Observable<Need> {
    return this.http.get<Need>(`http://localhost:8080/basket/${id}`);
  }

  updateNeed(need: Need): Observable<Need> {
    return this.http.put<Need>(`http://localhost:8080/basket/${need.id}`, need, this.httpOptions);
  }

  createNeed(need: Need): Observable<Need> {
    return this.http.post<Need>(`http://localhost:8080/basket`, need, this.httpOptions);
  }

  deleteNeed(id: number): Observable<void> {
    return this.http.delete<void>(`http://localhost:8080/basket/${id}`, this.httpOptions);
  }

  searchNeeds(query: string): Observable<Need[]> {
    return this.http.get<Need[]>(`http://localhost:8080/basket?name=${query}`, this.httpOptions);
  }

  checkoutNeeds(): Observable<void> {
    return this.http.post<void>(`http://localhost:8080/basket/checkout`, this.httpOptions);
  }
}

