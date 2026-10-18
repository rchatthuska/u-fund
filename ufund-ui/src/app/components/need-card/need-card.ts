import { Component, input, ViewChild } from '@angular/core';
import { NeedDetails } from '../need-details/need-details';
import { AuthService } from '../../services/auth.service';
import { Need } from '../../needs';

@Component({
  imports: [NeedDetails],
  selector: 'app-need-card',
  styleUrl: './need-card.css',
  templateUrl: './need-card.html',
})
export class NeedCard {
  @ViewChild('detailsModal') detailsModal!: NeedDetails;

  need = input.required<Need>();

  constructor(public authService: AuthService) {}

  onNameClick(): void {
    this.detailsModal.open(this.need());
  }
}
