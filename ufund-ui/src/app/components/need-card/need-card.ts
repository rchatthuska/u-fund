import { NeedManagementModal } from '../need-management-modal/need-management-modal';
import { Component, EventEmitter, input, Input, Output, ViewChild } from '@angular/core';
import { ConfirmModal } from '../confirm-modal/confirm-modal';
import { NeedDetails } from '../need-details/need-details';
import { AuthService } from '../../services/auth.service';
import { Need } from '../../needs';

@Component({
  imports: [ConfirmModal, NeedDetails, NeedManagementModal],
  selector: 'app-need-card',
  styleUrl: './need-card.css',
  templateUrl: './need-card.html',
})
export class NeedCard {
  @ViewChild('deleteModal') deleteModal!: ConfirmModal;
  @Output() needDeleted = new EventEmitter<void>();
  @ViewChild('detailsModal') detailsModal!: NeedDetails;
  @ViewChild('editModal') editModal!: NeedManagementModal;
  @Output() needUpdated = new EventEmitter<void>();
  @Output() needAdded = new EventEmitter<void>();
  @Input() deletable: boolean | undefined;
  @Input() message: string | undefined;

  need = input.required<Need>();

  constructor(public authService: AuthService) {}

  onDeleteClick(): void {
    this.deleteModal.open(`Are you sure you want to delete "${this.need().name}"?`, () => {
      this.needDeleted.emit();
    });
  }

  onAddClick(): void {
    this.needAdded.emit();
  }

  onNameClick(): void {
    this.detailsModal.open(this.need());
  }

  onEditClick(): void {
    this.editModal.open(this.need());
  }
}
