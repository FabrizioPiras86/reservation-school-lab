import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ReservationStatus } from '../../core/models/reservation-status';
import { Reservation, ReservationFilters } from '../../core/models/reservation.model';
import { Room } from '../../core/models/room.model';
import { RoomType } from '../../core/models/room-type';
import { getApiErrorMessage } from '../../core/services/error-utils';
import { ReservationService } from '../../core/services/reservation.service';
import { RoomService } from '../../core/services/room.service';

@Component({
  selector: 'app-reservation-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './reservation-list.component.html',
  styleUrl: './reservation-list.component.scss'
})
export class ReservationListComponent implements OnInit {

  reservations: Reservation[] = [];
  rooms: Room[] = [];
  loading = true;
  message: string | null = null;
  messageType: 'success' | 'danger' = 'success';
  readonly roomType = RoomType;
  readonly reservationStatus = ReservationStatus;
  filterForm: FormGroup;

  constructor(
    private readonly fb: FormBuilder,
    private readonly reservationService: ReservationService,
    private readonly roomService: RoomService
  ) {
    this.filterForm = this.fb.group({
      date: [''],
      roomId: [''],
      roomType: [''],
      status: ['']
    });
  }

  ngOnInit(): void {
    const flash = window.history.state?.flash as string | undefined;
    if (flash) {
      this.message = flash;
      this.messageType = 'success';
    }

    forkJoin({
      rooms: this.roomService.getRooms(),
      reservations: this.reservationService.getReservations()
    }).subscribe({
      next: ({ rooms, reservations }) => {
        this.rooms = rooms;
        this.reservations = reservations;
        this.loading = false;
      },
      error: (error) => {
        this.message = getApiErrorMessage(error, 'Unable to load reservations.');
        this.messageType = 'danger';
        this.loading = false;
      }
    });
  }

  applyFilters(): void {
    const raw = this.filterForm.value;
    const filters: ReservationFilters = {
      date: raw.date || null,
      roomId: raw.roomId ? Number(raw.roomId) : null,
      roomType: raw.roomType ? (raw.roomType as RoomType) : null,
      status: raw.status ? (raw.status as ReservationStatus) : null
    };

    this.loading = true;
    this.reservationService.getReservations(filters).subscribe({
      next: (reservations) => {
        this.reservations = reservations;
        this.loading = false;
      },
      error: (error) => {
        this.message = getApiErrorMessage(error, 'Unable to load reservations.');
        this.messageType = 'danger';
        this.loading = false;
      }
    });
  }

  resetFilters(): void {
    this.filterForm.reset({
      date: '',
      roomId: '',
      roomType: '',
      status: ''
    });
    this.applyFilters();
  }

  cancelReservation(reservation: Reservation): void {
    if (!window.confirm(`Cancel reservation for ${reservation.roomName}?`)) {
      return;
    }

    this.reservationService.cancelReservation(reservation.id).subscribe({
      next: () => {
        this.message = 'Reservation cancelled.';
        this.messageType = 'success';
        this.applyFilters();
      },
      error: (error) => {
        this.message = getApiErrorMessage(error, 'Unable to cancel reservation.');
        this.messageType = 'danger';
      }
    });
  }

  deleteReservation(reservation: Reservation): void {
    if (!window.confirm(`Delete reservation for ${reservation.roomName}?`)) {
      return;
    }

    this.reservationService.deleteReservation(reservation.id).subscribe({
      next: () => {
        this.message = 'Reservation deleted.';
        this.messageType = 'success';
        this.applyFilters();
      },
      error: (error) => {
        this.message = getApiErrorMessage(error, 'Unable to delete reservation.');
        this.messageType = 'danger';
      }
    });
  }

  roomTypeLabel(type: RoomType | null): string {
    if (type === RoomType.LABORATORY) {
      return 'Laboratory';
    }

    if (type === RoomType.CLASSROOM) {
      return 'Classroom';
    }

    return 'Unknown';
  }

  statusClass(status: ReservationStatus): string {
    return status === ReservationStatus.ACTIVE ? 'text-bg-success' : 'text-bg-secondary';
  }
}
