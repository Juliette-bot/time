import { DatePipe } from '@angular/common';
import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { DurationPipe } from '../../core/duration.pipe';
import { ListingService } from '../../core/listing.service';
import { Listing, ListingType } from '../../core/models';

@Component({
  selector: 'app-listings',
  imports: [FormsModule, RouterLink, DatePipe, DurationPipe],
  templateUrl: './listings.html',
})
export class Listings {
  private readonly listingService = inject(ListingService);
  private readonly router = inject(Router);

  /** ?q=... in the URL (bound by withComponentInputBinding) */
  readonly q = input<string>();

  protected query = '';
  protected readonly typeFilter = signal<ListingType | 'ALL'>('ALL');
  protected readonly listings = signal<Listing[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  protected readonly visible = computed(() => {
    const type = this.typeFilter();
    return type === 'ALL' ? this.listings() : this.listings().filter((l) => l.type === type);
  });

  constructor() {
    // Reloads every time ?q= changes
    effect(() => {
      const q = this.q()?.trim() ?? '';
      this.query = q;
      this.load(q);
    });
  }

  protected submit(): void {
    const q = this.query.trim();
    this.router.navigate([], { queryParams: { q: q.length >= 2 ? q : null } });
  }

  private load(q: string): void {
    this.loading.set(true);
    this.error.set(null);
    const request = q.length >= 2 ? this.listingService.search(q) : this.listingService.list();
    request.subscribe({
      next: (listings) => {
        this.listings.set(listings);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Impossible de charger les annonces.');
        this.loading.set(false);
      },
    });
  }
}
