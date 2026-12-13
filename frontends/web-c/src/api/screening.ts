import { request } from './request';

export const screeningApi = {
  byMovieAndDate: (movieId: number, date: string) =>
    request.get('/v1/screening/by-movie-date', { params: { movieId, date } }),
  byCinemaAndDate: (cinemaId: number, date: string) =>
    request.get('/v1/screening/by-cinema-date', { params: { cinemaId, date } }),
  detail: (id: number | string) => request.get(`/v1/screening/${id}`),
  holdSeats: (screeningId: number, seatIds: number[]) =>
    request.post('/v1/screening/hold-seats', { screeningId, seatIds }),
  releaseSeats: (screeningId: number, seatIds: number[]) =>
    request.post('/v1/screening/release-seats', { screeningId, seatIds }),
  seats: (screeningId: number | string) =>
    request.get(`/v1/screening/${screeningId}/seats`),
};
