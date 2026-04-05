import { RoomType } from './room-type';
import { ReservationStatus } from './reservation-status';

export interface Reservation {
  id: number;
  roomId: number;
  roomName: string;
  roomType: RoomType | null;
  requesterName: string;
  classGroup: string;
  reservationDate: string;
  startTime: string;
  endTime: string;
  purpose: string;
  notes: string | null;
  status: ReservationStatus;
}

export interface ReservationRequest {
  roomId: number;
  requesterName: string;
  classGroup: string;
  reservationDate: string;
  startTime: string;
  endTime: string;
  purpose: string;
  notes: string | null;
}

export interface ReservationFilters {
  date?: string | null;
  roomId?: number | null;
  roomType?: RoomType | null;
  status?: ReservationStatus | null;
}
