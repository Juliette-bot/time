import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Listing, CreateListingRequest } from './models';

@Injectable({ providedIn: 'root' })
export class ListingService {
  private readonly http = inject(HttpClient);

  /** Active listings, newest first */
  list(): Observable<Listing[]> {
    return this.http.get<Listing[]>('/api/listings');
  }

  /** Fuzzy search (typos and missing accents are OK), best match first */
  search(q: string): Observable<Listing[]> {
    return this.http.get<Listing[]>('/api/listings/search', {
      params: new HttpParams().set('q', q),
    });
  }

  get(id: number): Observable<Listing> {
    return this.http.get<Listing>(`/api/listings/${id}`);
  }

  create(request: CreateListingRequest): Observable<Listing> {
    return this.http.post<Listing>('/api/listings', request);
  }
}
