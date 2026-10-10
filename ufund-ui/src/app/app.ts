import { RouterLink, RouterOutlet } from '@angular/router';
import { AppService } from './services/app.service';
import { AuthService } from './services/auth.service';
import { Component, signal } from '@angular/core';

@Component({
  imports: [RouterOutlet, RouterLink],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('ufund-ui');

  constructor(
    public appService: AppService,
    public authService: AuthService,
  ) {}
}
