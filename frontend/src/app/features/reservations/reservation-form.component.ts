import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ReservationStatus } from '../../core/models/reservation-status';
import { ReservationRequest } from '../../core/models/reservation.model';
import { Room } from '../../core/models/room.model';
import { RoomType } from '../../core/models/room-type';
import { getApiErrorMessage } from '../../core/services/error-utils';
import { ReservationService } from '../../core/services/reservation.service';
import { RoomService } from '../../core/services/room.service';

@Component({
  selector: 'app-reservation-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './reservation-form.component.html',
  styleUrl: './reservation-form.component.scss'
})
export class ReservationFormComponent implements OnInit {

  readonly roomType = RoomType;
  readonly reservationStatus = ReservationStatus;
  reservationId: number | null = null;
  rooms: Room[] = [];
  message: string | null = null;
  messageType: 'success' | 'danger' = 'success';
  loading = true;
  currentStatus: ReservationStatus | null = null;
  form: FormGroup;

  constructor(
    private readonly fb: FormBuilder,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly roomService: RoomService,
    private readonly reservationService: ReservationService
  ) {
    this.form = this.fb.group({
      roomId: [null, Validators.required],
      requesterName: ['', [Validators.required, Validators.maxLength(120)]],
      classGroup: ['', [Validators.required, Validators.maxLength(60)]],
      reservationDate: ['', Validators.required],
      startTime: ['', Validators.required],
      endTime: ['', Validators.required],
      purpose: ['', [Validators.required, Validators.maxLength(160)]],
      notes: ['']
    });
  }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    this.reservationId = id ? Number(id) : null;

    this.roomService.getRooms().subscribe({
      next: (rooms) => {
        this.rooms = rooms;
        if (this.reservationId) {
          this.loadReservation(this.reservationId);
          return;
        }
        this.loading = false;
      },
      error: (error) => {
        this.message = getApiErrorMessage(error, 'Unable to load reservation form.');
        this.messageType = 'danger';
        this.loading = false;
      }
    });
  }

  private loadReservation(id: number): void {
    this.reservationService.getReservation(id).subscribe({
      next: (reservation) => {
        this.currentStatus = reservation.status;
        this.form.patchValue({
          roomId: reservation.roomId,
          requesterName: reservation.requesterName,
          classGroup: reservation.classGroup,
          reservationDate: reservation.reservationDate,
          startTime: reservation.startTime.slice(0, 5),
          endTime: reservation.endTime.slice(0, 5),
          purpose: reservation.purpose,
          notes: reservation.notes ?? ''
        });
        this.loading = false;
      },
      error: (error) => {
        this.message = getApiErrorMessage(error, 'Unable to load reservation details.');
        this.messageType = 'danger';
        this.loading = false;
      }
    });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const payload: ReservationRequest = {
      roomId: Number(this.form.value.roomId),
      requesterName: this.form.value.requesterName?.trim() ?? '',
      classGroup: this.form.value.classGroup?.trim() ?? '',
      reservationDate: this.form.value.reservationDate ?? '',
      startTime: this.form.value.startTime ?? '',
      endTime: this.form.value.endTime ?? '',
      purpose: this.form.value.purpose?.trim() ?? '',
      notes: this.form.value.notes?.trim() || null
    };

    const request$ = this.reservationId
      ? this.reservationService.updateReservation(this.reservationId, payload)
      : this.reservationService.createReservation(payload);

    request$.subscribe({
      next: () => {
        void this.router.navigate(['/reservations'], { state: { flash: `Reservation saved for ${payload.purpose}.` } });
      },
      error: (error) => {
        this.message = getApiErrorMessage(error, 'Unable to save reservation.');
        this.messageType = 'danger';
      }
    });
  }

  roomLabel(room: Room): string {
    const typeLabel = room.type === RoomType.CLASSROOM ? 'Classroom' : 'Laboratory';
    const availabilityLabel = room.available ? 'available' : 'unavailable';
    return `${room.name} · ${typeLabel} · ${availabilityLabel}`;
  }

  isRoomDisabled(room: Room): boolean {
    return !room.available;
  }
}
