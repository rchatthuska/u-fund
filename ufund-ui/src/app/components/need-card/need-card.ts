import { Component, EventEmitter, input, Output, ViewChild } from '@angular/core';
import { ConfirmModal } from '../confirm-modal/confirm-modal';
import { NeedDetails } from '../need-details/need-details';
import { AuthService } from '../../services/auth.service';
import { Need } from '../../needs';

@Component({
  imports: [ConfirmModal, NeedDetails],
  selector: 'app-need-card',
  styleUrl: './need-card.css',
  templateUrl: './need-card.html',
})
export class NeedCard {
  @ViewChild('deleteModal') deleteModal!: ConfirmModal;
  @Output() needDeleted = new EventEmitter<void>();
  @ViewChild('detailsModal') detailsModal!: NeedDetails;

  need = input.required<Need>();

  constructor(public authService: AuthService) {}

  onDeleteClick(): void {
    this.deleteModal.open(`Are you sure you want to delete "${this.need().name}"?`, () => {
      this.needDeleted.emit();
    });
  }

  onNameClick(): void {
    this.detailsModal.open(this.need());
  }
}
