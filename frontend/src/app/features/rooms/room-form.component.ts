import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { RoomRequest } from '../../core/models/room.model';
import { RoomType } from '../../core/models/room-type';
import { getApiErrorMessage } from '../../core/services/error-utils';
import { RoomService } from '../../core/services/room.service';

@Component({
  selector: 'app-room-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './room-form.component.html',
  styleUrl: './room-form.component.scss'
})
export class RoomFormComponent implements OnInit {

  readonly roomType = RoomType;
  roomId: number | null = null;
  message: string | null = null;
  messageType: 'success' | 'danger' = 'success';
  form: FormGroup;

  constructor(
    private readonly fb: FormBuilder,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly roomService: RoomService
  ) {
    this.form = this.fb.group({
      name: ['', [Validators.required, Validators.maxLength(120)]],
      type: [RoomType.CLASSROOM, Validators.required],
      capacity: [20, [Validators.required, Validators.min(1)]],
      equipment: [''],
      available: [true]
    });
  }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    this.roomId = id ? Number(id) : null;

    if (this.roomId) {
      this.loadRoom(this.roomId);
    }
  }

  get isEditMode(): boolean {
    return this.roomId !== null;
  }

  loadRoom(id: number): void {
    this.roomService.getRoom(id).subscribe({
      next: (room) => {
        this.form.patchValue({
          name: room.name,
          type: room.type,
          capacity: room.capacity,
          equipment: room.equipment ?? '',
          available: room.available
        });
      },
      error: (error) => {
        this.message = getApiErrorMessage(error, 'Unable to load room.');
        this.messageType = 'danger';
      }
    });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const payload: RoomRequest = {
      name: this.form.value.name?.trim() ?? '',
      type: this.form.value.type as RoomType,
      capacity: Number(this.form.value.capacity),
      equipment: this.form.value.equipment?.trim() || null,
      available: Boolean(this.form.value.available)
    };

    const request$ = this.roomId
      ? this.roomService.updateRoom(this.roomId, payload)
      : this.roomService.createRoom(payload);

    request$.subscribe({
      next: () => {
        void this.router.navigate(['/rooms'], { state: { flash: `Room ${payload.name} saved.` } });
      },
      error: (error) => {
        this.message = getApiErrorMessage(error, 'Unable to save room.');
        this.messageType = 'danger';
      }
    });
  }
}
