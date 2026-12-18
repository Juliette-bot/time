import { Routes } from '@angular/router';
import { guestGuard } from './core/auth.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./pages/listings/listings').then((m) => m.Listings),
    title: 'Annonces · Échange de Temps',
  },
  {
    path: 'annonces/:id',
    loadComponent: () =>
      import('./pages/listing-detail/listing-detail').then((m) => m.ListingDetail),
    title: 'Annonce · Échange de Temps',
  },
  {
    path: 'connexion',
    canActivate: [guestGuard],
    loadComponent: () => import('./pages/login/login').then((m) => m.Login),
    title: 'Connexion · Échange de Temps',
  },
  {
    path: 'inscription',
    canActivate: [guestGuard],
    loadComponent: () => import('./pages/register/register').then((m) => m.Register),
    title: 'Inscription · Échange de Temps',
  },
  { path: '**', redirectTo: '' },
];
