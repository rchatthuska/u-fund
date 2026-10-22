import { LoginModal } from './components/login-modal/login-modal';
import { Component, signal, ViewChild } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { AuthService } from './services/auth.service';
import { AppService } from './services/app.service';
import { MessageService } from './services/message.service';

@Component({
  imports: [RouterOutlet, RouterLink, LoginModal],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  @ViewChild('loginModal') loginModal!: LoginModal;
  protected readonly title = signal('ufund-ui');

  constructor(
    public appService: AppService,
    public authService: AuthService,
    public messageService: MessageService,
  ) {}
}
