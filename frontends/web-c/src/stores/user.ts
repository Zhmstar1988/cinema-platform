import { defineStore } from 'pinia';
import { ref } from 'vue';
import { request } from '@/api/request';

export const useUserStore = defineStore('user', () => {
  const profile = ref<any>(null);
  const bookings = ref<any[]>([]);
  const favorites = ref<any[]>([]);

  async function fetchProfile() {
    const res = await request.get('/v1/user/profile');
    profile.value = res.data;
    return res.data;
  }

  async function fetchBookings() {
    const res = await request.get('/v1/user/bookings');
    bookings.value = res.data || [];
    return bookings.value;
  }

  async function fetchFavorites() {
    const res = await request.get('/v1/user/favorites');
    favorites.value = res.data || [];
    return favorites.value;
  }

  async function updateProfile(patch: Record<string, any>) {
    const res = await request.put('/v1/user/profile', patch);
    profile.value = res.data;
    return res.data;
  }

  async function addFavorite(movieId: number) {
    await request.post(`/v1/user/favorites/${movieId}`);
    await fetchFavorites();
  }

  async function removeFavorite(movieId: number) {
    await request.delete(`/v1/user/favorites/${movieId}`);
    await fetchFavorites();
  }

  return {
    profile, bookings, favorites,
    fetchProfile, fetchBookings, fetchFavorites, updateProfile,
    addFavorite, removeFavorite,
  };
});
