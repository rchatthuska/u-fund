import { authGuard } from './guards/auth.guard';
import { Basket } from './pages/basket/basket';
import { NeedPage } from './pages/need/need';
import { Home } from './pages/home/home';
import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', component: Home },
  { path: 'need/:slug', component: NeedPage },
  { path: 'basket', component: Basket, canActivate: [authGuard] },
];
