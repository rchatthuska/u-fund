import { HttpErrorResponse } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';

export type MessageKind = 'success' | 'error';

// The backend sends every message and error as { "message": "..." }
export interface ApiMessage {
  message: string;
}

/**
 * Shows a short message to the user at the bottom of the page.
 * Error text comes from the backend when it sends one.
 */
@Injectable({ providedIn: 'root' })
export class MessageService {
  readonly text = signal<string>('');
  readonly kind = signal<MessageKind>('success');
  private timer?: ReturnType<typeof setTimeout>;

  /**
   * Gets the message the backend sent with an error, or the fallback if there is none.
   */
  static errorText(err: unknown, fallback: string): string {
    if (err instanceof HttpErrorResponse) {
      const message = (err.error as Partial<ApiMessage> | null)?.message;
      if (typeof message === 'string' && message.length > 0) {
        return message;
      }
      if (err.status === 0) {
        return 'Cannot reach the server. Please try again later.';
      }
    }
    return fallback;
  }

  success(text: string): void {
    this.show(text, 'success');
  }

  error(err: unknown, fallback: string): void {
    this.show(MessageService.errorText(err, fallback), 'error');
  }

  clear(): void {
    clearTimeout(this.timer);
    this.text.set('');
  }

  private show(text: string, kind: MessageKind): void {
    clearTimeout(this.timer);
    this.kind.set(kind);
    this.text.set(text);
    // Errors stay up longer so there is time to read them
    this.timer = setTimeout(() => this.clear(), kind === 'error' ? 8000 : 4000);
  }
}
