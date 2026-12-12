package com.fooddelivery.food;

import com.fooddelivery.food.dto.FoodItemRequest;
import com.fooddelivery.food.dto.FoodItemResponse;
import com.fooddelivery.food.entity.FoodItem;
import com.fooddelivery.food.repository.FoodItemRepository;
import com.fooddelivery.food.service.FoodItemService;
import com.fooddelivery.infrastructure.storage.FileStorageService;
import com.fooddelivery.restaurant.entity.Restaurant;
import com.fooddelivery.restaurant.repository.RestaurantRepository;
import com.fooddelivery.user.entity.User;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FoodItemServiceTest {

    @Mock
    private FoodItemRepository foodItemRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private FoodItemService foodItemService;

    private Restaurant restaurant(User owner) {
        Restaurant r = new Restaurant();
        r.setId(1L);
        r.setName("Tandoor House");
        r.setOwner(owner);
        r.setOpen(false);
        return r;
    }

    private FoodItemRequest request() {
        FoodItemRequest request = new FoodItemRequest();
        request.setName("Butter Naan");
        request.setDescription("Fresh from the tandoor");
        request.setPrice(new BigDecimal("60.00"));
        return request;
    }

    @Test
    void createFoodItem_shouldSaveForOwner() {
        User owner = new User();
        owner.setId(5L);
        owner.setRole(User.Role.RESTAURANT_OWNER);

        Restaurant r = restaurant(owner);
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(r));
        when(foodItemRepository.save(any(FoodItem.class))).thenAnswer(inv -> {
            FoodItem f = inv.getArgument(0);
            f.setId(100L);
            return f;
        });

        FoodItemResponse response = foodItemService.createFoodItem(1L, request(), owner);

        assertEquals("Butter Naan", response.name());
        assertEquals(new BigDecimal("60.00"), response.price());
        assertTrue(response.available());
    }

    @Test
    void createFoodItem_shouldRejectOtherOwners() {
        User owner = new User();
        owner.setId(5L);
        owner.setRole(User.Role.RESTAURANT_OWNER);

        User stranger = new User();
        stranger.setId(9L);
        stranger.setRole(User.Role.RESTAURANT_OWNER);

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant(owner)));

        assertThrows(AccessDeniedException.class,
                () -> foodItemService.createFoodItem(1L, request(), stranger));
        verify(foodItemRepository, never()).save(any());
    }

    @Test
    void uploadFoodItemImage_shouldStoreAndLink() {
        User owner = new User();
        owner.setId(5L);
        owner.setRole(User.Role.RESTAURANT_OWNER);

        Restaurant r = restaurant(owner);
        FoodItem item = new FoodItem();
        item.setId(100L);
        item.setRestaurant(r);
        item.setName("Butter Naan");
        item.setPrice(new BigDecimal("60.00"));

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(r));
        when(foodItemRepository.findById(100L)).thenReturn(Optional.of(item));
        when(fileStorageService.store(any(), any())).thenReturn("food-items/x.png");
        when(foodItemRepository.save(any(FoodItem.class))).thenAnswer(inv -> inv.getArgument(0));

        MockMultipartFile file = new MockMultipartFile(
                "file", "naan.png", "image/png", new byte[] {1, 2, 3});

        FoodItemResponse response =
                foodItemService.uploadFoodItemImage(1L, 100L, file, owner);

        assertEquals("food-items/x.png", response.imageUrl());
    }

    @Test
    void updateFoodItem_shouldRejectForeignRestaurant() {
        User owner = new User();
        owner.setId(5L);
        owner.setRole(User.Role.RESTAURANT_OWNER);

        Restaurant r = restaurant(owner);
        Restaurant other = new Restaurant();
        other.setId(2L);

        FoodItem item = new FoodItem();
        item.setId(100L);
        item.setRestaurant(other);

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(r));
        when(foodItemRepository.findById(100L)).thenReturn(Optional.of(item));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> foodItemService.updateFoodItem(1L, 100L, request(), owner));

        assertEquals(404, ex.getStatusCode().value());
    }
}
