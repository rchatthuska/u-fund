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
    console.log("getting needs");
    return this.http.get<Need[]>(`http://localhost:8080/basket`);
  }

  addNeed(need: Need): Observable<Need> {
    console.log(`Adding ${need.id}`);
    return this.http.put<Need>(`http://localhost:8080/basket/${need.id}`, need, this.httpOptions);
  }

  deleteNeed(id: number): Observable<void> {
    console.log(`Deleting ${id}`)
    return this.http.delete<void>(`http://localhost:8080/basket/${id}`, this.httpOptions);
  }

  searchNeeds(query: string): Observable<Need[]> {
    console.log(`Searching ${query}`)
    return this.http.get<Need[]>(`http://localhost:8080/basket?name=${query}`, this.httpOptions);
  }

  checkoutNeeds(): Observable<void> {
    console.log(`Checking out needs`)
    return this.http.post<void>(`http://localhost:8080/basket/checkout`, this.httpOptions);
  }
}

