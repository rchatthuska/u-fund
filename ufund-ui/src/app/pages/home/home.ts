import { Component, inject, signal, WritableSignal } from '@angular/core';
import { NeedCard } from '../../components/need-card/need-card';
import { NeedService } from '../../services/need.service';
import { AuthService } from '../../services/auth.service';
import { AppService } from '../../services/app.service';
import { distinctUntilChanged, Subject } from 'rxjs';
import { Need } from '../../needs';

@Component({
  imports: [NeedCard],
  selector: 'app-home',
  styleUrl: './home.css',
  templateUrl: './home.html',
})
export class Home {
  constructor(
    private app: AppService,
    public authService: AuthService,
  ) {
    this.app.setHeader('Cleaning the Lake of America');
  }

  private needService: NeedService = inject(NeedService);
  protected needs: WritableSignal<Need[]> = signal<Need[]>([]);
  private searchText = new Subject<string>();

  onInput(event: Event) {
    const input = event.target as HTMLInputElement;
    this.searchText.next(input.value);
  }

  getNeeds(): void {
    this.needService.getNeeds().subscribe((needs) => this.needs.set(needs));
  }

  ngOnInit(): void {
    this.getNeeds();
    this.searchText.pipe(distinctUntilChanged()).subscribe((value) => {
      if (value.trim().length > 0) {
        this.search(value);
      } else {
        this.getNeeds();
      }
    });
  }

  deleteNeed(need: Need): void {
    this.needService.deleteNeed(need.id).subscribe(() => this.getNeeds());
  }

  search(query: string): void {
    query = query.trim();
    this.needService.searchNeeds(query).subscribe((needs) => this.needs.set(needs));
  }
}
