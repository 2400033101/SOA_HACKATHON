
package com.quickbite.restaurantservice.controller;

import com.quickbite.restaurantservice.model.MenuItem;
import com.quickbite.restaurantservice.service.MenuItemService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/menu-items")
public class MenuItemController {

    private final MenuItemService service;

    public MenuItemController(MenuItemService service) {
        this.service = service;
    }

    // ADD FOOD ITEM
    @PostMapping
    public ResponseEntity<MenuItem> create(
            @PathVariable Long restaurantId,
            @RequestBody MenuItem item) {

        if (item.getName() == null || item.getName().isBlank()
                || item.getPrice() == null
                || item.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().build();
        }

        MenuItem saved = service.create(restaurantId, item);

        if (saved == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // GET FOOD ITEMS FOR A RESTAURANT
    @GetMapping
    public List<MenuItem> getByRestaurant(
            @PathVariable Long restaurantId) {
        return service.getByRestaurant(restaurantId);
    }

    // UPDATE FOOD ITEM
    @PutMapping("/{menuItemId}")
    public ResponseEntity<MenuItem> update(
            @PathVariable Long restaurantId,
            @PathVariable Long menuItemId,
            @RequestBody MenuItem input) {

        MenuItem existing = service.getById(menuItemId);

        if (existing == null
                || !existing.getRestaurant().getId().equals(restaurantId)) {
            return ResponseEntity.notFound().build();
        }

        if (input.getName() == null || input.getName().isBlank()
                || input.getPrice() == null
                || input.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(service.update(menuItemId, input));
    }

    // DELETE FOOD ITEM
    @DeleteMapping("/{menuItemId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long restaurantId,
            @PathVariable Long menuItemId) {

        MenuItem existing = service.getById(menuItemId);

        if (existing == null
                || !existing.getRestaurant().getId().equals(restaurantId)) {
            return ResponseEntity.notFound().build();
        }

        service.delete(menuItemId);
        return ResponseEntity.noContent().build();
    }
}
