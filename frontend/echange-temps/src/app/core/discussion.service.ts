import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class DiscussionService {
  private readonly http = inject(HttpClient);

  /** Contacts the author of a listing with a first message */
  start(listingId: number, content: string): Observable<{ id: number }> {
    return this.http.post<{ id: number }>('/api/discussions', { listingId, content });
  }
}
