import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Room } from '../../core/models/room.model';
import { RoomType } from '../../core/models/room-type';
import { RoomService } from '../../core/services/room.service';
import { getApiErrorMessage } from '../../core/services/error-utils';

@Component({
  selector: 'app-room-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './room-list.component.html',
  styleUrl: './room-list.component.scss'
})
export class RoomListComponent implements OnInit {

  rooms: Room[] = [];
  loading = true;
  message: string | null = null;
  messageType: 'success' | 'danger' = 'success';
  readonly roomType = RoomType;

  constructor(private readonly roomService: RoomService) {
  }

  ngOnInit(): void {
    const flash = window.history.state?.flash as string | undefined;
    if (flash) {
      this.message = flash;
      this.messageType = 'success';
    }

    this.loadRooms();
  }

  loadRooms(): void {
    this.loading = true;
    this.roomService.getRooms().subscribe({
      next: (rooms) => {
        this.rooms = rooms;
        this.loading = false;
      },
      error: (error) => {
        this.message = getApiErrorMessage(error, 'Unable to load rooms.');
        this.messageType = 'danger';
        this.loading = false;
      }
    });
  }

  deleteRoom(room: Room): void {
    if (!window.confirm(`Delete ${room.name}?`)) {
      return;
    }

    this.roomService.deleteRoom(room.id).subscribe({
      next: () => {
        this.message = `Room ${room.name} deleted.`;
        this.messageType = 'success';
        this.loadRooms();
      },
      error: (error) => {
        this.message = getApiErrorMessage(error, 'Unable to delete room.');
        this.messageType = 'danger';
      }
    });
  }

  typeLabel(type: RoomType): string {
    return type === RoomType.CLASSROOM ? 'Classroom' : 'Laboratory';
  }
}
