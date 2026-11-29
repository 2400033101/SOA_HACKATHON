package com.quickbite.restaurantservice.controller;
import org.springframework.beans.factory.annotation.Value;
import com.quickbite.restaurantservice.model.Restaurant;
import com.quickbite.restaurantservice.service.RestaurantService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService service;

    public RestaurantController(RestaurantService service) {
        this.service = service;
    }

    // CREATE restaurant
    @PostMapping
    public ResponseEntity<Restaurant> create(
            @RequestBody Restaurant restaurant) {

        if (restaurant.getName() == null
                || restaurant.getName().isBlank()
                || restaurant.getCuisine() == null
                || restaurant.getCuisine().isBlank()
                || restaurant.getAddress() == null
                || restaurant.getAddress().isBlank()
                || restaurant.getPhone() == null
                || restaurant.getPhone().isBlank()) {

            return ResponseEntity.badRequest().build();
        }

        Restaurant saved = service.create(restaurant);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

 // GET all restaurants
    @GetMapping
    public List<Restaurant> all(
            @Value("${local.server.port:${server.port:unknown}}") String port) {

        System.out.println(
            "Restaurant Service instance handling request: " + port
        );

        return service.all();
    }
    // GET restaurant by ID
    @GetMapping("/{id}")
    public ResponseEntity<Restaurant> find(@PathVariable Long id) {

        Restaurant restaurant = service.find(id);

        if (restaurant == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(restaurant);
    }

    // UPDATE restaurant
    @PutMapping("/{id}")
    public ResponseEntity<Restaurant> update(
            @PathVariable Long id,
            @RequestBody Restaurant input) {

        if (input.getName() == null || input.getName().isBlank()
                || input.getCuisine() == null || input.getCuisine().isBlank()
                || input.getAddress() == null || input.getAddress().isBlank()
                || input.getPhone() == null || input.getPhone().isBlank()) {

            return ResponseEntity.badRequest().build();
        }

        Restaurant updated = service.update(id, input);

        if (updated == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updated);
    }

    // DELETE restaurant
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        boolean deleted = service.delete(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}