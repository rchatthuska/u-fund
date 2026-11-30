import { NeedManagementModal } from '../../components/need-management-modal/need-management-modal';
import { Component, effect, inject, signal, ViewChild, WritableSignal } from '@angular/core';
import { NeedCard } from '../../components/need-card/need-card';
import { MessageService } from '../../services/message.service';
import { BasketService } from '../../services/basket.service';
import { AuthService } from '../../services/auth.service';
import { NeedService } from '../../services/need.service';
import { AppService } from '../../services/app.service';
import { distinctUntilChanged, Subject } from 'rxjs';
import { Need } from '../../needs';

@Component({
  imports: [NeedCard, NeedManagementModal],
  selector: 'app-home',
  styleUrl: './home.css',
  templateUrl: './home.html',
})
export class Home {
  @ViewChild('createNeedModal') createNeedModal!: NeedManagementModal;

  constructor(
    private app: AppService,
    public authService: AuthService,
  ) {
    this.app.setHeader('Cleaning the "Lake of America"');

    effect(() => {
      if (this.authService.isLoggedIn()) {
        this.getAmounts();
      }
    });
  }

  private needService: NeedService = inject(NeedService);
  private basketService: BasketService = inject(BasketService);
  private messages: MessageService = inject(MessageService);
  protected needs: WritableSignal<Need[]> = signal<Need[]>([]);
  protected amounts: WritableSignal<Record<number, number>> = signal<Record<number, number>>({});
  private searchText = new Subject<string>();

  onInput(event: Event) {
    const input = event.target as HTMLInputElement;
    this.searchText.next(input.value);
  }

  getNeeds(): void {
    this.needService.getNeeds().subscribe({
      next: (needs) => this.needs.set(needs),
      error: (err) => this.messages.error(err, 'Could not load needs'),
    });
  }

  getAmounts(): void {
    this.basketService.getAmounts().subscribe({
      next: (amounts) => this.amounts.set(amounts),
      error: (err) => this.messages.error(err, 'Could not load basket amounts'),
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
    this.needService.deleteNeed(need.id).subscribe({
      next: () => {
        this.messages.success(`Deleted ${need.name}`);
        this.getNeeds();
      },
      error: (err) => this.messages.error(err, `Could not delete ${need.name}`),
    });
  }

  addNeed(need: Need, amount: number): void {
    this.basketService.addNeed(need, amount).subscribe({
      next: () => {
        this.messages.success(`Added ${need.name} to your basket`);
        this.getNeeds();
        this.getAmounts();
      },
      error: (err) => this.messages.error(err, `Could not add ${need.name} to your basket`),
    });
  }

  search(query: string): void {
    query = query.trim();
    this.needService.searchNeeds(query).subscribe({
      next: (needs) => this.needs.set(needs),
      error: (err) => this.messages.error(err, 'Could not search needs'),
    });
  }

  onCreateNeed(): void {
    this.createNeedModal.open();
  }

  onNeedSaved(): void {
    this.getNeeds();
  }
}
