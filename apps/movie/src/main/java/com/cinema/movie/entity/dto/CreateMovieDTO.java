package com.cinema.movie.entity.dto;
import lombok.Data;
import java.time.LocalDate;

@Data
public class CreateMovieDTO {
    private String title;
    private Long categoryId;
    private String director;
    private Integer duration;
    private LocalDate releaseDate;
    private String description;
}
