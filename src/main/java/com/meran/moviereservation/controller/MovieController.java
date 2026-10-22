
package com.meran.moviereservation.controller;

import com.meran.moviereservation.model.Movie;
import com.meran.moviereservation.repository.MovieRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieRepository movieRepository;

    public MovieController(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    // Get all movies
    @GetMapping
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    // Add a movie
    @PostMapping
    public Movie addMovie(@RequestBody Movie movie) {
        return movieRepository.save(movie);
    }

    // Search movie by ID
    @GetMapping("/{id}")
    public Optional<Movie> getMovieById(@PathVariable Long id) {
        return movieRepository.findById(id);
    }

    // Update a movie
    @PutMapping("/{id}")
    public Movie updateMovie(
            @PathVariable Long id,
            @RequestBody Movie updatedMovie) {

        Movie movie = movieRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Movie not found"));

        movie.setTitle(updatedMovie.getTitle());
        movie.setDescription(updatedMovie.getDescription());
        movie.setGenre(updatedMovie.getGenre());
        movie.setDurationMinutes(updatedMovie.getDurationMinutes());
        movie.setPosterUrl(updatedMovie.getPosterUrl());

        return movieRepository.save(movie);
    }

    // Delete a movie
    @DeleteMapping("/{id}")
    public String deleteMovie(@PathVariable Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Movie not found"));

        movieRepository.delete(movie);
        return "Movie deleted successfully";
    }
}
