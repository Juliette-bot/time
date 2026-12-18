import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { DiscussionService } from '../../core/discussion.service';
import { DurationPipe } from '../../core/duration.pipe';
import { ListingService } from '../../core/listing.service';
import { ApiError, Listing } from '../../core/models';

@Component({
  selector: 'app-listing-detail',
  imports: [FormsModule, RouterLink, DatePipe, DurationPipe],
  templateUrl: './listing-detail.html',
})
export class ListingDetail {
  private readonly listingService = inject(ListingService);
  private readonly discussionService = inject(DiscussionService);
  protected readonly auth = inject(AuthService);

  /** :id in the URL */
  readonly id = input.required<string>();

  protected readonly listing = signal<Listing | null>(null);
  protected readonly notFound = signal(false);
  protected readonly isMine = computed(() => this.listing()?.author.id === this.auth.user()?.id);

  protected message = '';
  protected readonly sending = signal(false);
  protected readonly sent = signal(false);
  protected readonly sendError = signal<string | null>(null);

  constructor() {
    effect(() => {
      this.listingService.get(Number(this.id())).subscribe({
        next: (listing) => this.listing.set(listing),
        error: () => this.notFound.set(true),
      });
    });
  }

  protected contact(): void {
    const content = this.message.trim();
    const listing = this.listing();
    if (!content || !listing) return;
    this.sending.set(true);
    this.sendError.set(null);
    this.discussionService.start(listing.id, content).subscribe({
      next: () => {
        this.sent.set(true);
        this.sending.set(false);
        this.message = '';
      },
      error: (err: HttpErrorResponse) => {
        this.sendError.set((err.error as ApiError | null)?.message ?? 'Envoi impossible.');
        this.sending.set(false);
      },
    });
  }
}
