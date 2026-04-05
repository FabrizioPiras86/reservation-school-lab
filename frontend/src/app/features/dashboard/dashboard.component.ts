import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ReservationStatus } from '../../core/models/reservation-status';
import { RoomType } from '../../core/models/room-type';
import { Reservation } from '../../core/models/reservation.model';
import { Room } from '../../core/models/room.model';
import { ReservationService } from '../../core/services/reservation.service';
import { RoomService } from '../../core/services/room.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit {

  rooms: Room[] = [];
  reservations: Reservation[] = [];
  loading = true;

  constructor(
    private readonly roomService: RoomService,
    private readonly reservationService: ReservationService
  ) {
  }

  ngOnInit(): void {
    forkJoin({
      rooms: this.roomService.getRooms(),
      reservations: this.reservationService.getReservations()
    }).subscribe({
      next: ({ rooms, reservations }) => {
        this.rooms = rooms;
        this.reservations = reservations;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  get totalRooms(): number {
    return this.rooms.length;
  }

  get activeReservations(): number {
    return this.reservations.filter((reservation) => reservation.status === ReservationStatus.ACTIVE).length;
  }

  get todayReservations(): number {
    const today = this.localDateString(new Date());
    return this.reservations.filter((reservation) => reservation.reservationDate === today).length;
  }

  get classrooms(): number {
    return this.rooms.filter((room) => room.type === RoomType.CLASSROOM).length;
  }

  get laboratories(): number {
    return this.rooms.filter((room) => room.type === RoomType.LABORATORY).length;
  }

  private localDateString(date: Date): string {
    const local = new Date(date.getTime() - date.getTimezoneOffset() * 60000);
    return local.toISOString().slice(0, 10);
  }
}
