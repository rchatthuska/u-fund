import { ChangeDetectorRef, Component, ElementRef, inject, ViewChild } from '@angular/core';

@Component({
  imports: [],
  selector: 'app-confirm-modal',
  styleUrl: './confirm-modal.css',
  templateUrl: './confirm-modal.html',
})
export class ConfirmModal {
  @ViewChild('modal') modalRef!: ElementRef<HTMLDialogElement>;
  private cdr = inject(ChangeDetectorRef);

  message = '';
  private onConfirm?: () => void;
  private onCancel?: () => void;

  open(message: string, onConfirm?: () => void, onCancel?: () => void): void {
    this.message = message;
    this.onConfirm = onConfirm;
    this.onCancel = onCancel;
    this.cdr.detectChanges();
    this.modalRef.nativeElement.showModal();
    document.body.style.overflow = 'hidden';
  }

  close(): void {
    this.modalRef.nativeElement.close();
    document.body.style.overflow = '';
  }

  confirm(): void {
    if (this.onConfirm) this.onConfirm();
    this.close();
  }

  cancel(): void {
    if (this.onCancel) this.onCancel();
    this.close();
  }

  onBackdropClick(event: MouseEvent): void {
    if (event.target === this.modalRef.nativeElement) {
      this.cancel();
    }
  }
}
