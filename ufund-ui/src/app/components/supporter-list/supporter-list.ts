import { Component, inject, Input } from '@angular/core';
import { NeedService} from '../../services/need.service';
import { MessageService } from '../../services/message.service';
import { KeyValuePipe } from '@angular/common';

@Component({
  imports: [KeyValuePipe],
  selector: 'app-supporter-list',
  styleUrl: './supporter-list.css',
  templateUrl: './supporter-list.html',
})
export class SupporterList {
  @Input({ required: true }) id!: number;

  private needService: NeedService = inject(NeedService);
  private messages = inject(MessageService);

  data: Record<string, number> = {};

  ngOnInit(): void {
    this.needService.helpers(this.id).subscribe({
      next: d => this.data = d,
      error: (err) => this.messages.error(err, 'Could not load needs'),
    });
  }
}
