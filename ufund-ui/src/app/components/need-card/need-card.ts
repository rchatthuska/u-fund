import { Component, EventEmitter, input, Input, Output, ViewChild, computed } from '@angular/core';
import { NeedManagementModal } from '../need-management-modal/need-management-modal';
import { ConfirmModal } from '../confirm-modal/confirm-modal';
import { NeedDetails } from '../need-details/need-details';
import { AuthService } from '../../services/auth.service';
import { FormsModule } from '@angular/forms';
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
  @Input() basketAmount: number | undefined;
  @Input() editable: boolean | undefined;

  amountSelected: number = 0;

  need = input.required<Need>();

  max = computed(() => {
    const needAmount = amount(this.need());
    if (this.basketAmount !== undefined) {
      return needAmount - this.basketAmount;
    }
    return needAmount;
  });

  constructor(public authService: AuthService) {}

  ngOnInit(): void {
    if (this.basketAmount !== undefined) {
      this.amountSelected = this.basketAmount;
    }
  }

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
