import { LoginModal } from './components/login-modal/login-modal';
import { Component, signal, ViewChild } from '@angular/core';
import { MessageService } from './services/message.service';
import { RouterLink, RouterOutlet } from '@angular/router';
import { AuthService } from './services/auth.service';
import { AppService } from './services/app.service';
import { Toast } from './components/toast/toast';
import { ChangePasswordModal } from './components/change-password-modal/change-password-modal';

@Component({
  imports: [RouterOutlet, RouterLink, LoginModal, Toast, ChangePasswordModal],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  @ViewChild('loginModal') loginModal!: LoginModal;
  
  @ViewChild('changePasswordModal')
  changePasswordModal!: ChangePasswordModal;
  
  protected readonly title = signal('ufund-ui');

  constructor(
    public appService: AppService,
    public authService: AuthService,
    public messageService: MessageService,
  ) {}
}
