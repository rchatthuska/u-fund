import {
  ChangeDetectorRef,
  Component,
  ElementRef,
  EventEmitter,
  inject,
  Output,
  ViewChild,
} from '@angular/core';
import { NeedService } from '../../services/need.service';
import { FormsModule } from '@angular/forms';
import { MessageService } from '../../services/message.service';
import { Need, NeedBase } from '../../needs';

@Component({
  imports: [FormsModule],
  selector: 'app-need-management-modal',
  styleUrl: './need-management-modal.css',
  templateUrl: './need-management-modal.html',
})
export class NeedManagementModal {
  @ViewChild('modal') modalRef!: ElementRef<HTMLDialogElement>;
  @Output() needSaved = new EventEmitter<void>();

  private needService = inject(NeedService);
  private cdr = inject(ChangeDetectorRef);

  // Base fields
  name = '';
  description = '';
  type: 'monetary' | 'volunteer' | 'physical' = 'monetary';
  headerImageUrl: string | null = null;
  headerImagePreview: string | null = null;

  // Monetary fields
  targetAmount = 0;
  amountFunded = 0;

  // Volunteer fields
  hoursRequired = 0;
  hoursPledged = 0;

  // Physical fields
  quantityRequired = 0;
  quantityProvided = 0;
  unitPrice = 0;

  isEditMode = false;
  currentNeedId?: number;
  fieldErrors: Record<string, string> = {};

  private isValidPositiveNumber(value: unknown): boolean {
    return typeof value === 'number' && Number.isFinite(value) && value > 0;
  }

  private isValidNonNegativeNumber(value: unknown): boolean {
    return typeof value === 'number' && Number.isFinite(value) && value >= 0;
  }

  private validate(): boolean {
    this.fieldErrors = {};

    // Base fields
    if (!this.name.trim()) {
      this.fieldErrors['name'] = 'Name is required';
    }
    if (!this.description.trim()) {
      this.fieldErrors['description'] = 'Description is required';
    }

    if (this.type === 'monetary') {
      if (!this.isValidPositiveNumber(this.targetAmount)) {
        this.fieldErrors['targetAmount'] = 'Target amount must be greater than 0';
      }
      if (this.isEditMode) {
        if (!this.isValidNonNegativeNumber(this.amountFunded)) {
          this.fieldErrors['amountFunded'] = 'Amount funded must be 0 or greater';
        } else if (
          this.isValidPositiveNumber(this.targetAmount) &&
          this.amountFunded > this.targetAmount
        ) {
          this.fieldErrors['amountFunded'] = 'Amount funded cannot exceed target amount';
        }
      }
    } else if (this.type === 'volunteer') {
      if (!this.isValidPositiveNumber(this.hoursRequired)) {
        this.fieldErrors['hoursRequired'] = 'Hours required must be greater than 0';
      }
      if (this.isEditMode) {
        if (!this.isValidNonNegativeNumber(this.hoursPledged)) {
          this.fieldErrors['hoursPledged'] = 'Hours pledged must be 0 or greater';
        } else if (
          this.isValidPositiveNumber(this.hoursRequired) &&
          this.hoursPledged > this.hoursRequired
        ) {
          this.fieldErrors['hoursPledged'] = 'Hours pledged cannot exceed hours required';
        }
      }
    } else {
      if (!this.isValidPositiveNumber(this.quantityRequired)) {
        this.fieldErrors['quantityRequired'] = 'Quantity required must be greater than 0';
      }
      if (this.isEditMode) {
        if (!this.isValidNonNegativeNumber(this.quantityProvided)) {
          this.fieldErrors['quantityProvided'] = 'Quantity provided must be 0 or greater';
        } else if (
          this.isValidPositiveNumber(this.quantityRequired) &&
          this.quantityProvided > this.quantityRequired
        ) {
          this.fieldErrors['quantityProvided'] =
            'Quantity provided cannot exceed quantity required';
        }
      }
      if (!this.isValidPositiveNumber(this.unitPrice)) {
        this.fieldErrors['unitPrice'] = 'Unit price must be greater than 0';
      }
    }

    return Object.keys(this.fieldErrors).length === 0;
  }

  private clearFieldError(field: string): void {
    if (this.fieldErrors[field]) {
      delete this.fieldErrors[field];
    }
  }

  hasError(field: string): boolean {
    return !!this.fieldErrors[field];
  }

  getError(field: string): string {
    return this.fieldErrors[field] || '';
  }

  open(need?: Need): void {
    this.fieldErrors = {};

    if (need) {
      this.isEditMode = true;
      this.currentNeedId = need.id;
      this.name = need.name;
      this.description = need.description;
      this.type = need.type;
      this.headerImageUrl = need.headerImageUrl || null;
      this.headerImagePreview = need.headerImageUrl || null;

      if (need.type === 'monetary') {
        this.targetAmount = need.targetAmount;
        this.amountFunded = need.amountFunded;
      } else if (need.type === 'volunteer') {
        this.hoursRequired = need.hoursRequired;
        this.hoursPledged = need.hoursPledged;
      } else if (need.type === 'physical') {
        this.quantityRequired = need.quantityRequired;
        this.quantityProvided = need.quantityProvided;
        this.unitPrice = need.unitPrice;
      }
    } else {
      // for creating
      this.isEditMode = false;
      this.currentNeedId = undefined;
      this.name = '';
      this.description = '';
      this.type = 'monetary';
      this.targetAmount = 0;
      this.amountFunded = 0;
      this.hoursRequired = 0;
      this.hoursPledged = 0;
      this.quantityRequired = 0;
      this.quantityProvided = 0;
      this.unitPrice = 0;
      this.headerImageUrl = null;
      this.headerImagePreview = null;
    }

    this.cdr.detectChanges();
    this.modalRef.nativeElement.showModal();
    document.body.style.overflow = 'hidden';
  }

  close(): void {
    this.modalRef.nativeElement.close();
    document.body.style.overflow = '';
  }

  onTypeChange(): void {
    if (!this.isEditMode) {
      this.targetAmount = 0;
      this.amountFunded = 0;
      this.hoursRequired = 0;
      this.hoursPledged = 0;
      this.quantityRequired = 0;
      this.quantityProvided = 0;
      this.unitPrice = 0;
    }
    this.fieldErrors = {};
  }

  onFieldInput(field: string): void {
    this.clearFieldError(field);
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files[0]) {
      const file = input.files[0];
      const reader = new FileReader();
      reader.onload = (e) => {
        const base64 = e.target?.result as string;
        this.headerImageUrl = base64;
        this.headerImagePreview = base64;
      };
      reader.readAsDataURL(file);
    }
  }

  removeImage(): void {
    this.headerImageUrl = null;
    this.headerImagePreview = null;
  }

  submit(): void {
    if (!this.validate()) {
      return;
    }

    let need: Need;
    const base: NeedBase = {
      id: this.currentNeedId || 0,
      name: this.name.trim(),
      description: this.description.trim(),
    };
    if (this.headerImageUrl) {
      base.headerImageUrl = this.headerImageUrl;
    }

    if (this.type === 'monetary') {
      need = {
        ...base,
        type: 'monetary',
        targetAmount: this.targetAmount,
        amountFunded: this.amountFunded,
      };
    } else if (this.type === 'volunteer') {
      need = {
        ...base,
        type: 'volunteer',
        hoursRequired: this.hoursRequired,
        hoursPledged: this.hoursPledged,
      };
    } else {
      need = {
        ...base,
        type: 'physical',
        quantityRequired: this.quantityRequired,
        quantityProvided: this.quantityProvided,
        unitPrice: this.unitPrice,
      };
    }

    const operation = this.isEditMode
      ? this.needService.updateNeed(need)
      : this.needService.createNeed(need);

    operation.subscribe({
      next: () => {
        this.needSaved.emit();
        this.close();
      },
      error: (err) => {
        // e.g. 'A need named "Blankets" already exists' (409)
        this.fieldErrors['submit'] = MessageService.errorText(
          err,
          this.isEditMode
            ? 'Failed to update need. Please try again.'
            : 'Failed to create need. Please try again.',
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
