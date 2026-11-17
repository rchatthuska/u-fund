import { ChangeDetectorRef, Component, ElementRef, inject, signal, ViewChild, EventEmitter, Output, } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { MessageService } from '../../services/message.service';

@Component({
  imports: [FormsModule],
  selector: 'app-login-modal',
  styleUrl: './login-modal.css',
  templateUrl: './login-modal.html',
})
export class LoginModal {
  @ViewChild('modal') modalRef!: ElementRef<HTMLDialogElement>;
  private cdr = inject(ChangeDetectorRef);
  private authService = inject(AuthService);

  @Output() forgotPassword = new EventEmitter<void>();

  username = '';
  password = '';
  // A signal, so the page redraws as soon as the server's error arrives
  errorMessage = signal('');

  openForgotPassword(): void {
    this.close();
    this.forgotPassword.emit();
  }

  open(): void {
    this.username = '';
    this.password = '';
    this.errorMessage.set('');
    this.cdr.detectChanges();
    this.modalRef.nativeElement.showModal();
    document.body.style.overflow = 'hidden';
  }

  close(): void {
    this.modalRef.nativeElement.close();
    document.body.style.overflow = '';
  }

  submit(): void {
    this.authService.login(this.username, this.password).subscribe({
      next: (success) => {
        if (success) {
          this.close();
        } else {
          this.errorMessage.set('Invalid username or password');
        }
      },
      error: (err) => {
        // e.g. "Username and password are required" (400)
        this.errorMessage.set(MessageService.errorText(err, 'Login failed. Please try again.'));
      },
    });
  }

  onBackdropClick(event: MouseEvent): void {
    if (event.target === this.modalRef.nativeElement) {
      this.close();
    }
  }
}
