import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class AppService {
  headerText = signal<string>('');

  setHeader(text: string) {
    this.headerText.set(text);
  }
}
