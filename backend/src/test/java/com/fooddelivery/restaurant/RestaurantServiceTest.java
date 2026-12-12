package com.fooddelivery.restaurant;

import com.fooddelivery.common.exception.RestaurantNotFoundException;
import com.fooddelivery.restaurant.dto.RestaurantRequest;
import com.fooddelivery.restaurant.dto.RestaurantResponse;
import com.fooddelivery.restaurant.entity.Restaurant;
import com.fooddelivery.restaurant.repository.RestaurantRepository;
import com.fooddelivery.restaurant.service.RestaurantService;
import com.fooddelivery.user.entity.User;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private RestaurantService restaurantService;

    private User user(User.Role role, long id) {
        User user = new User();
        user.setId(id);
        user.setName("Test User");
        user.setEmail("user@example.com");
        user.setPassword("encoded");
        user.setRole(role);
        user.setEnabled(true);
        return user;
    }

    private RestaurantRequest request() {
        RestaurantRequest request = new RestaurantRequest();
        request.setName("Tandoor House");
        request.setAddress("12 MG Road, Bengaluru");
        request.setCuisineType("North Indian");
        request.setPhoneNumber("+91 98765 43210");
        return request;
    }

    @Test
    void createRestaurant_shouldAssignOwnerAndStartClosed() {
        User owner = user(User.Role.RESTAURANT_OWNER, 5L);

        when(restaurantRepository.save(any(Restaurant.class))).thenAnswer(inv -> {
            Restaurant r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        RestaurantResponse response = restaurantService.createRestaurant(request(), owner);

        assertEquals("Tandoor House", response.name());
        assertFalse(response.open());

        ArgumentCaptor<Restaurant> captor = ArgumentCaptor.forClass(Restaurant.class);
        verify(restaurantRepository).save(captor.capture());
        assertEquals(owner, captor.getValue().getOwner());
    }

    @Test
    void createRestaurant_shouldRejectCustomers() {
        User customer = user(User.Role.CUSTOMER, 6L);

        assertThrows(AccessDeniedException.class,
                () -> restaurantService.createRestaurant(request(), customer));
        verifyNoInteractions(restaurantRepository);
    }

    @Test
    void updateRestaurant_shouldRejectNonOwner() {
        User owner = user(User.Role.RESTAURANT_OWNER, 5L);
        User otherOwner = user(User.Role.RESTAURANT_OWNER, 9L);

        Restaurant existing = new Restaurant();
        existing.setId(1L);
        existing.setOwner(owner);
        existing.setOpen(false);

        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(existing));

        assertThrows(AccessDeniedException.class,
                () -> restaurantService.updateRestaurant(1L, request(), otherOwner));
        verify(restaurantRepository, never()).save(any());
    }

    @Test
    void getRestaurantById_shouldThrowNotFound() {
        when(restaurantRepository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(RestaurantNotFoundException.class,
                () -> restaurantService.getRestaurantById(42L));
    }
}
