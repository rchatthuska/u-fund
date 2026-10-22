import { NeedManagementModal } from '../../components/need-management-modal/need-management-modal';
import { Component, inject, signal, ViewChild, WritableSignal } from '@angular/core';
import { NeedCard } from '../../components/need-card/need-card';
import { AuthService } from '../../services/auth.service';
import { AppService } from '../../services/app.service';
import { BasketService } from '../../services/basket.service';
import { MessageService } from '../../services/message.service';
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
    this.app.setHeader('Funding Basket');
  }

  private basketService: BasketService = inject(BasketService);
  private messages: MessageService = inject(MessageService);
  protected needs: WritableSignal<Need[]> = signal<Need[]>([]);
  private searchText = new Subject<string>();

  onInput(event: Event) {
    const input = event.target as HTMLInputElement;
    this.searchText.next(input.value);
  }

  getNeeds(): void {
    this.basketService.getNeeds().subscribe({
      next: (needs) => this.needs.set(needs),
      error: (err) => this.messages.error(err, 'Could not load your basket'),
    });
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
    this.basketService.deleteNeed(need.id).subscribe({
      next: () => {
        this.messages.success(`Removed ${need.name} from your basket`);
        this.getNeeds();
      },
      error: (err) => this.messages.error(err, `Could not remove ${need.name}`),
    });
  }

  search(query: string): void {
    query = query.trim();
    this.basketService.searchNeeds(query).subscribe({
      next: (needs) => this.needs.set(needs),
      error: (err) => this.messages.error(err, 'Could not search your basket'),
    });
  }

  checkout(): void {
    this.basketService.checkoutNeeds().subscribe({
      next: (response) => {
        this.messages.success(response.message);
        this.getNeeds();
      },
      // e.g. someone else funded a need first; nothing is charged and the basket stays
      error: (err) => this.messages.error(err, 'Checkout failed'),
    });
  }

  onNeedSaved(): void {
    this.getNeeds();
  }
}
