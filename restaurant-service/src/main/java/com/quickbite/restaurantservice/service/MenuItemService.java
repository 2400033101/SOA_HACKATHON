
package com.quickbite.restaurantservice.service;

import com.quickbite.restaurantservice.model.MenuItem;
import com.quickbite.restaurantservice.model.Restaurant;
import com.quickbite.restaurantservice.repository.MenuItemRepository;
import com.quickbite.restaurantservice.repository.RestaurantRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    public MenuItemService(
            MenuItemRepository menuItemRepository,
            RestaurantRepository restaurantRepository) {

        this.menuItemRepository = menuItemRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public MenuItem create(Long restaurantId, MenuItem item) {

        Restaurant restaurant = restaurantRepository
                .findById(restaurantId)
                .orElse(null);

        if (restaurant == null) {
            return null;
        }

        item.setRestaurant(restaurant);

        return menuItemRepository.save(item);
    }

    public List<MenuItem> getByRestaurant(Long restaurantId) {
        return menuItemRepository.findByRestaurantId(restaurantId);
    }

    public List<MenuItem> getAll() {
        return menuItemRepository.findAll();
    }

    public MenuItem getById(Long id) {
        return menuItemRepository.findById(id).orElse(null);
    }

    public MenuItem update(Long id, MenuItem input) {

        MenuItem existing = getById(id);

        if (existing == null) {
            return null;
        }

        existing.setName(input.getName());
        existing.setDescription(input.getDescription());
        existing.setPrice(input.getPrice());
        existing.setAvailable(input.isAvailable());

        return menuItemRepository.save(existing);
    }

    public boolean delete(Long id) {

        if (!menuItemRepository.existsById(id)) {
            return false;
        }

        menuItemRepository.deleteById(id);
        return true;
    }
}
