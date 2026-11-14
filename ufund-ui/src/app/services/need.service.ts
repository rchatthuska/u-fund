import { HttpClient, HttpHeaders } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable, of } from 'rxjs';
import { Need } from '../needs';

@Service()
export class NeedService {
  private http: HttpClient = inject(HttpClient);

  private httpOptions = {
    headers: new HttpHeaders({
      'Content-Type': 'application/json',
    }),
  };

  getNeeds(): Observable<Need[]> {
    return this.http.get<Need[]>(`http://localhost:8080/cupboard`);
  }

  getNeed(id: number): Observable<Need> {
    return this.http.get<Need>(`http://localhost:8080/cupboard/${id}`);
  }

  updateNeed(need: Need): Observable<Need> {
    return this.http.put<Need>(`http://localhost:8080/cupboard/${need.id}`, need, this.httpOptions);
  }

  createNeed(need: Need): Observable<Need> {
    return this.http.post<Need>(`http://localhost:8080/cupboard`, need, this.httpOptions);
  }

  deleteNeed(id: number): Observable<void> {
    return this.http.delete<void>(`http://localhost:8080/cupboard/${id}`, this.httpOptions);
  }

  searchNeeds(query: string): Observable<Need[]> {
    return this.http.get<Need[]>(`http://localhost:8080/cupboard?name=${query}`, this.httpOptions);
  }

  helpers(id: number): Observable<Record<string, number>> {
    return this.http.get<Record<string, number>>(`http://localhost:8080/cupboard/${id}/helpers`, this.httpOptions);
  }
}
