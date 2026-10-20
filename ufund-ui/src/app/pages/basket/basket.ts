import { NeedManagementModal } from '../../components/need-management-modal/need-management-modal';
import { Component, inject, signal, ViewChild, WritableSignal } from '@angular/core';
import { NeedCard } from '../../components/need-card/need-card';
import { AuthService } from '../../services/auth.service';
import { AppService } from '../../services/app.service';
import { BasketService } from '../../services/basket.service';
import { distinctUntilChanged, Subject } from 'rxjs';
import { Need } from '../../needs';

@Component({
  imports: [NeedCard],
  selector: 'app-basket',
  styleUrl: './basket.css',
  templateUrl: './basket.html',
})
export class Basket {
  constructor(
    private app: AppService,
    public authService: AuthService,
  ) {
    this.app.setHeader('Cleaning the Lake of America');
  }

  private basketService: BasketService = inject(BasketService);
  protected needs: WritableSignal<Need[]> = signal<Need[]>([]);
  private searchText = new Subject<string>();

  onInput(event: Event) {
    const input = event.target as HTMLInputElement;
    this.searchText.next(input.value);
  }

  getNeeds(): void {
    this.basketService.getNeeds().subscribe((needs) => this.needs.set(needs));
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
    this.basketService.deleteNeed(need.id).subscribe(() => this.getNeeds());
  }

  search(query: string): void {
    query = query.trim();
    this.basketService.searchNeeds(query).subscribe((needs) => this.needs.set(needs));
  }

  checkout(): void {
    this.basketService.checkoutNeeds().subscribe(() => this.getNeeds());
  }

  onNeedSaved(): void {
    this.getNeeds();
  }
}
