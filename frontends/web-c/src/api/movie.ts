import { request } from './request';

export interface MovieQuery {
  genre?: string;
  year?: number;
  rating?: number;
  sort?: string;
  page?: number;
  size?: number;
  keyword?: string;
}

export const movieApi = {
  list: (params: MovieQuery) => request.get('/v1/movie/list', { params }),
  detail: (id: number | string) => request.get(`/v1/movie/${id}`),
  search: (keyword: string) => request.get('/v1/movie/search', { params: { keyword } }),
  topHot: () => request.get('/v1/movie/hot/top'),
  nowShowing: () => request.get('/v1/movie/now-showing'),
  comingSoon: () => request.get('/v1/movie/coming-soon'),
};
