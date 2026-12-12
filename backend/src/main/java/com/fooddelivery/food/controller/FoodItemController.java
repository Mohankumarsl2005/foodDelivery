
package com.fooddelivery.food.controller;

import com.fooddelivery.user.entity.User;
import com.fooddelivery.user.repository.UserRepository;

import com.fooddelivery.common.util.AuthUtils;

import jakarta.validation.Valid;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.fooddelivery.food.dto.FoodItemRequest;
import com.fooddelivery.food.dto.FoodItemResponse;
import com.fooddelivery.food.service.FoodItemService;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/food-items")
public class FoodItemController {

    private final FoodItemService foodItemService;
    private final UserRepository userRepository;

    public FoodItemController(
            FoodItemService foodItemService,
            UserRepository userRepository) {
        this.foodItemService = foodItemService;
        this.userRepository = userRepository;
    }

    // Get available food items for a restaurant
    @GetMapping
    public List<FoodItemResponse> getFoodItems(
            @PathVariable Long restaurantId) {

        return foodItemService.getFoodItems(restaurantId);
    }

    // Add a food item
    @PostMapping
    public FoodItemResponse createFoodItem(
            @PathVariable Long restaurantId,
            @Valid @RequestBody FoodItemRequest request,
            Authentication authentication) {

        User currentUser = getAuthenticatedUser(authentication);

        return foodItemService.createFoodItem(
                restaurantId,
                request,
                currentUser
        );
    }

    // Upload an image for a food item
    @PostMapping("/{foodItemId}/image")
    public FoodItemResponse uploadFoodItemImage(
            @PathVariable Long restaurantId,
            @PathVariable Long foodItemId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        User currentUser = getAuthenticatedUser(authentication);

        return foodItemService.uploadFoodItemImage(
                restaurantId,
                foodItemId,
                file,
                currentUser
        );
    }

    // Update a food item
    @PutMapping("/{foodItemId}")
    public FoodItemResponse updateFoodItem(
            @PathVariable Long restaurantId,
            @PathVariable Long foodItemId,
            @Valid @RequestBody FoodItemRequest request,
            Authentication authentication) {

        User currentUser = getAuthenticatedUser(authentication);

        return foodItemService.updateFoodItem(
                restaurantId,
                foodItemId,
                request,
                currentUser
        );
    }

    // Delete a food item
    @DeleteMapping("/{foodItemId}")
    public String deleteFoodItem(
            @PathVariable Long restaurantId,
            @PathVariable Long foodItemId,
            Authentication authentication) {

        User currentUser = getAuthenticatedUser(authentication);

        foodItemService.deleteFoodItem(
                restaurantId,
                foodItemId,
                currentUser
        );

        return "Food item deleted successfully";
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userRepository
                .findByEmail(AuthUtils.requireEmail(authentication))
                .orElseThrow(() -> new AccessDeniedException(
                        "Authenticated user not found"
                ));
    }
}
