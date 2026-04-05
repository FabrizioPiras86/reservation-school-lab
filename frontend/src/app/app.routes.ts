import { Routes } from '@angular/router';
import { DashboardComponent } from './features/dashboard/dashboard.component';
import { RoomFormComponent } from './features/rooms/room-form.component';
import { RoomListComponent } from './features/rooms/room-list.component';
import { ReservationFormComponent } from './features/reservations/reservation-form.component';
import { ReservationListComponent } from './features/reservations/reservation-list.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  { path: 'dashboard', component: DashboardComponent },
  { path: 'rooms', component: RoomListComponent },
  { path: 'rooms/new', component: RoomFormComponent },
  { path: 'rooms/:id/edit', component: RoomFormComponent },
  { path: 'reservations', component: ReservationListComponent },
  { path: 'reservations/new', component: ReservationFormComponent },
  { path: 'reservations/:id/edit', component: ReservationFormComponent },
  { path: '**', redirectTo: 'dashboard' }
];
