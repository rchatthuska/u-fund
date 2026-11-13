import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class AppService {
  headerText = signal<string>('');
  imageShown = signal<boolean>(true);

  setHeader(text: string) {
    this.headerText.set(text);
  }

  setImage(value: boolean) {
    this.imageShown.set(value);
  }
}
