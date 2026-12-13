package com.cinema.movie.service;

import com.cinema.movie.entity.po.MovieDO;
import com.cinema.movie.entity.dto.CreateMovieDTO;

public interface MovieService {
    MovieDO create(CreateMovieDTO dto);
    MovieDO rate(Long movieId, Long userId, int star);
    MovieDO detail(Long id);
}
