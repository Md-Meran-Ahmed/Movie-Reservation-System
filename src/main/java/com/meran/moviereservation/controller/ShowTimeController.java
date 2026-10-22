
package com.meran.moviereservation.controller;

import com.meran.moviereservation.model.Movie;
import com.meran.moviereservation.model.ShowTime;
import com.meran.moviereservation.repository.MovieRepository;
import com.meran.moviereservation.repository.ShowTimeRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/showtimes")
public class ShowTimeController {

    private final ShowTimeRepository showTimeRepository;
    private final MovieRepository movieRepository;

    public ShowTimeController(
            ShowTimeRepository showTimeRepository,
            MovieRepository movieRepository) {
        this.showTimeRepository = showTimeRepository;
        this.movieRepository = movieRepository;
    }

    @GetMapping
    public List<ShowTime> getAllShowTimes() {
        return showTimeRepository.findAll();
    }

    @PostMapping
    public ShowTime addShowTime(@RequestBody ShowTime showTime) {
        Long movieId = showTime.getMovie().getId();

        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new RuntimeException("Movie not found"));

        showTime.setMovie(movie);
        showTime.setAvailableSeats(showTime.getTotalSeats());

        return showTimeRepository.save(showTime);
    }
}
