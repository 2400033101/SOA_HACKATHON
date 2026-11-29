
package com.quickbite.restaurantservice.service;

import com.quickbite.restaurantservice.model.Restaurant;
import com.quickbite.restaurantservice.repository.RestaurantRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RestaurantService {

    private final RestaurantRepository repository;

    public RestaurantService(RestaurantRepository repository) {
        this.repository = repository;
    }

    // Create restaurant
    public Restaurant create(Restaurant restaurant) {
        if (restaurant.getMaxOrders() <= 0) {
            throw new IllegalArgumentException(
                    "Maximum orders must be greater than zero");
        }

        return repository.save(restaurant);
    }

    // Get all restaurants
    public List<Restaurant> all() {
        return repository.findAll();
    }

    // Find restaurant by ID
    public Restaurant find(Long id) {
        return repository.findById(id).orElse(null);
    }

    // Update restaurant
    public Restaurant update(Long id, Restaurant input) {
        Optional<Restaurant> optional = repository.findById(id);

        if (optional.isEmpty()) {
            return null;
        }

        if (input.getMaxOrders() <= 0) {
            throw new IllegalArgumentException(
                    "Maximum orders must be greater than zero");
        }

        Restaurant restaurant = optional.get();

        restaurant.setName(input.getName());
        restaurant.setCuisine(input.getCuisine());
        restaurant.setAddress(input.getAddress());
        restaurant.setPhone(input.getPhone());
        restaurant.setOpen(input.isOpen());
        restaurant.setMaxOrders(input.getMaxOrders());

        return repository.save(restaurant);
    }

    // Delete restaurant
    public boolean delete(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }

        repository.deleteById(id);
        return true;
    }
}
