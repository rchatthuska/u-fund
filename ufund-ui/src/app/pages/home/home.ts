import { Component, inject, signal, WritableSignal } from '@angular/core';
import { NeedCard } from '../../components/need-card/need-card';
import { NeedService } from '../../services/need.service';
import { AppService } from '../../services/app.service';
import { Need } from '../../needs';

@Component({
  imports: [NeedCard],
  selector: 'app-home',
  styleUrl: './home.css',
  templateUrl: './home.html',
})
export class Home {
  constructor(private app: AppService) {
    this.app.setHeader('Cleaning the Lake of America');
  }

  private needService: NeedService = inject(NeedService);
  protected needs: WritableSignal<Need[]> = signal<Need[]>([]);

  getNeeds(): void {
    this.needService.getNeeds().subscribe((needs) => this.needs.set(needs));
  }

  ngOnInit(): void {
    this.getNeeds();
  }

  search(query: string): void {
    query = query.trim();
    this.needService.searchNeeds(query).subscribe((needs) => this.needs.set(needs));
  }
}
