import { RoomType } from './room-type';

export interface Room {
  id: number;
  name: string;
  type: RoomType;
  capacity: number;
  equipment: string | null;
  available: boolean;
}

export interface RoomRequest {
  name: string;
  type: RoomType;
  capacity: number;
  equipment: string | null;
  available: boolean;
}
