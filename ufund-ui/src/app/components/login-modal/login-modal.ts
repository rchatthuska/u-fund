import { ChangeDetectorRef, Component, ElementRef, inject, ViewChild, EventEmitter, Output, } from '@angular/core';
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
  errorMessage = '';

  openForgotPassword(): void {
    this.close();
    this.forgotPassword.emit();
  }

  open(): void {
    this.username = '';
    this.password = '';
    this.errorMessage = '';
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
          this.errorMessage = 'Invalid username or password';
        }
      },
      error: (err) => {
        // e.g. "Username is required" (400)
        this.errorMessage = MessageService.errorText(err, 'Login failed. Please try again.');
      },
    });
  }

  onBackdropClick(event: MouseEvent): void {
    if (event.target === this.modalRef.nativeElement) {
      this.close();
    }
  }
}
