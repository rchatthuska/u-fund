import {
  ChangeDetectorRef,
  Component,
  ElementRef,
  ViewChild,
  inject,
} from '@angular/core';

import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { MessageService } from '../../services/message.service';

@Component({
  selector: 'app-change-password-modal',
  imports: [FormsModule],
  templateUrl: './change-password-modal.html',
  styleUrl: './change-password-modal.css',
})
export class ChangePasswordModal {
  @ViewChild('modal')
  modalRef!: ElementRef<HTMLDialogElement>;

  private cdr = inject(ChangeDetectorRef);
  private authService = inject(AuthService);
  private messageService = inject(MessageService);

  username = '';
  password = '';
  confirmPassword = '';
  errorMessage = '';
  isLoggedIn = false;
  isSubmitting = false;

  open(): void {
    this.isLoggedIn = this.authService.isLoggedIn();

    this.username = '';
    this.password = '';
    this.confirmPassword = '';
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

    if (this.isSubmitting) {
      return;
    }

    this.isSubmitting = true;

    this.errorMessage = '';

    if (!this.isLoggedIn && !this.username.trim()) {
      this.errorMessage = 'Username is required';
      this.isSubmitting = false;
      return;
    }

    if (!this.password.trim()) {
      this.errorMessage = 'Password is required';
      this.isSubmitting = false;
      return;
    }

    if (this.password !== this.confirmPassword) {
      this.errorMessage = 'Passwords do not match';
      this.isSubmitting = false;
      return;
    }

    const username = this.isLoggedIn
      ? this.authService.username()
      : this.username;

    this.authService.changePassword(
      username,
      this.password
    ).subscribe({
      next: () => {
        this.isSubmitting = false;

        this.messageService.success(
          'Password changed successfully.'
        );

        this.close();
      },
      error: (err) => {
        this.isSubmitting = false;

        console.error(err);

        this.errorMessage = MessageService.errorText(
          err,
          'Unable to change password'
        );

        this.messageService.error(
          err,
          'Unable to change password'
        );
      },
    });
  }

  onBackdropClick(event: MouseEvent): void {
    if (event.target === this.modalRef.nativeElement) {
      this.close();
    }
  }
}