import {
  signal,
  inject,
  Component,
  EventEmitter,
  input,
  Input,
  Output,
  ViewChild,
  computed,
} from '@angular/core';
import { NeedService } from '../../services/need.service';
import { AuthService } from '../../services/auth.service';
import { MessageService } from '../../services/message.service';
import { BasketService } from '../../services/basket.service';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Need, amount } from '../../needs';
import { SupporterList } from '../../components/supporter-list/supporter-list';

@Component({
  imports: [FormsModule, SupporterList],
  selector: 'app-need',
  styleUrl: './need.css',
  templateUrl: './need.html',
})
export class NeedPage {
  private route = inject(ActivatedRoute);
  private needService = inject(NeedService);
  private basketService = inject(BasketService);
  private messages: MessageService = inject(MessageService);
  private authService = inject(AuthService);
  @Input() basketAmount: number | undefined;

  need = signal<Need | null>(null);
  amountSelected: number = 0;

  max = computed(() => {
    const n = this.need();
    if (n === null) {
      return NaN;
    }

    const needAmount = amount(n);
    if (this.basketAmount !== undefined) {
      return needAmount - this.basketAmount;
    }
    return needAmount;
  });

  ngOnInit(): void {
    this.route.paramMap.subscribe((params) => {
      this.needService.getNeed(Number(params.get('slug'))).subscribe({
        next: (need) => this.need.set(need),
        error: (err) => this.messages.error(err, 'Could not find need'),
      });
    });

    if (this.basketAmount !== undefined) {
      this.amountSelected = this.basketAmount;
    }
  }

  addNeed(): void {
    const n = this.need();
    if (n === null) {
      this.messages.error(null, `Could not add unknown need to your basket`);
      return;
    }

    this.basketService.addNeed(n, this.amountSelected).subscribe({
      next: () => {
        this.messages.success(`Added ${n.name} to your basket`);
      },
      error: (err) => this.messages.error(err, `Could not add ${n.name} to your basket`),
    });
  }
}
