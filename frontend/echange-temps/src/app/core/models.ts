export type Role = 'USER' | 'ADMIN';

export interface User {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  postalCode: string;
  role: Role;
}

export interface RegisterRequest {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  postalCode: string;
}

/** Same shape as the backend ApiError */
export interface ApiError {
  status: number;
  message: string;
  violations: { field: string; message: string }[];
  timestamp: string;
}

export type ListingType = 'OFFER' | 'REQUEST';
export type ListingStatus = 'PENDING' | 'ACTIVE' | 'REJECTED' | 'CLOSED';

export interface Listing {
  id: number;
  title: string;
  description: string;
  type: ListingType;
  status: ListingStatus;
  durationMinutes: number | null;
  author: { id: number; firstName: string };
  createdAt: string;
  moderationReason: string | null;
}

export interface CreateListingRequest {
  title: string;
  description: string;
  type: ListingType;
  durationMinutes: number | null;
}
