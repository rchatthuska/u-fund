import { NeedManagementModal } from '../need-management-modal/need-management-modal';
import { Component, EventEmitter, input, Input, Output, ViewChild, computed } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ConfirmModal } from '../confirm-modal/confirm-modal';
import { NeedDetails } from '../need-details/need-details';
import { AuthService } from '../../services/auth.service';
import { Need, amount } from '../../needs';

@Component({
  imports: [ConfirmModal, NeedDetails, NeedManagementModal, FormsModule],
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
  @Output() needAdded = new EventEmitter<number>();
  @Input() deletable: boolean | undefined;
  @Input() message: string | undefined;

  amountSelected: number = 0;

  need = input.required<Need>();

  max = computed(() => amount(this.need()));

  constructor(public authService: AuthService) {}

  onDeleteClick(): void {
    this.deleteModal.open(`Are you sure you want to delete "${this.need().name}"?`, () => {
      this.needDeleted.emit();
    });
  }

  onAddClick(): void {
    this.needAdded.emit(this.amountSelected);
  }

  onNameClick(): void {
    this.detailsModal.open(this.need());
  }

  onEditClick(): void {
    this.editModal.open(this.need());
  }
}
