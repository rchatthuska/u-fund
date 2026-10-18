import { AuthService } from '../../services/auth.service';
import { Component, input } from '@angular/core';
import { Need } from '../../needs';

@Component({
  imports: [],
  selector: 'app-need-card',
  styleUrl: './need-card.css',
  templateUrl: './need-card.html',
})
export class NeedCard {
  need = input.required<Need>();

  constructor(public authService: AuthService) {}
}
