import { Component } from '@angular/core';
import { AppService } from '../../services/app.service';

@Component({
  imports: [],
  selector: 'app-home',
  styleUrl: './home.css',
  templateUrl: './home.html',
})
export class Home {
  constructor(private app: AppService) {
    this.app.setHeader('Cleaning the Lake of America');
  }
}
