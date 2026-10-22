import { LoginModal } from './components/login-modal/login-modal';
import { Component, signal, ViewChild } from '@angular/core';
import { MessageService } from './services/message.service';
import { RouterLink, RouterOutlet } from '@angular/router';
import { AuthService } from './services/auth.service';
import { AppService } from './services/app.service';
import { Toast } from './components/toast/toast';

@Component({
  imports: [RouterOutlet, RouterLink, LoginModal, Toast],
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
