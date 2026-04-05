import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Reservation, ReservationFilters, ReservationRequest } from '../models/reservation.model';

@Injectable({
  providedIn: 'root'
})
export class ReservationService {

  private readonly apiUrl = `${environment.apiBaseUrl}/reservations`;

  constructor(private readonly http: HttpClient) {
  }

  getReservations(filters: ReservationFilters = {}): Observable<Reservation[]> {
    let params = new HttpParams();

    if (filters.date) {
      params = params.set('date', filters.date);
    }

    if (filters.roomId !== undefined && filters.roomId !== null) {
      params = params.set('roomId', filters.roomId.toString());
    }

    if (filters.roomType) {
      params = params.set('roomType', filters.roomType);
    }

    if (filters.status) {
      params = params.set('status', filters.status);
    }

    return this.http.get<Reservation[]>(this.apiUrl, { params });
  }

  getReservation(id: number): Observable<Reservation> {
    return this.http.get<Reservation>(`${this.apiUrl}/${id}`);
  }

  createReservation(request: ReservationRequest): Observable<Reservation> {
    return this.http.post<Reservation>(this.apiUrl, request);
  }

  updateReservation(id: number, request: ReservationRequest): Observable<Reservation> {
    return this.http.put<Reservation>(`${this.apiUrl}/${id}`, request);
  }

  cancelReservation(id: number): Observable<Reservation> {
    return this.http.patch<Reservation>(`${this.apiUrl}/${id}/cancel`, {});
  }

  deleteReservation(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
