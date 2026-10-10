import { Component } from '@angular/core';
import { AppService } from '../../services/app.service';

@Component({
  imports: [],
  selector: 'app-basket',
  styleUrl: './basket.css',
  templateUrl: './basket.html',
})
export class Basket {
  constructor(private app: AppService) {
    this.app.setHeader('Funding Basket');
  }
}
