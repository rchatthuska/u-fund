import { Component, ElementRef, signal, viewChild } from '@angular/core';
import { Need } from '../../needs';

@Component({
  imports: [],
  selector: 'app-need-details',
  styleUrl: './need-details.css',
  templateUrl: './need-details.html',
})
export class NeedDetails {
  private modalRef = viewChild.required<ElementRef<HTMLDialogElement>>('modal');
  need = signal<Need | null>(null);

  open(need: Need): void {
    this.need.set(need);
    this.modalRef().nativeElement.showModal();
    document.body.style.overflow = 'hidden';
  }

  close(): void {
    this.modalRef().nativeElement.close();
    document.body.style.overflow = '';
  }

  onBackdropClick(event: MouseEvent): void {
    if (event.target === this.modalRef().nativeElement) {
      this.close();
    }
  }
}
