import { NeedManagementModal } from '../../components/need-management-modal/need-management-modal';
import { Component, inject, signal, ViewChild, WritableSignal } from '@angular/core';
import { NeedCard } from '../../components/need-card/need-card';
import { NeedService } from '../../services/need.service';
import { BasketService } from '../../services/basket.service';
import { AuthService } from '../../services/auth.service';
import { AppService } from '../../services/app.service';
import { MessageService } from '../../services/message.service';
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
  }

  private needService: NeedService = inject(NeedService);
  private basketService: BasketService = inject(BasketService);
  private messages: MessageService = inject(MessageService);
  protected needs: WritableSignal<Need[]> = signal<Need[]>([]);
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
      },
      // e.g. "Your basket already covers everything still needed for ..." (409)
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
