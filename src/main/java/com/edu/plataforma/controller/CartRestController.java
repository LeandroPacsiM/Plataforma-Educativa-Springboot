package com.edu.plataforma.controller;

import com.edu.plataforma.dto.CartItemDTO;
import com.edu.plataforma.dto.CheckoutRequest;
import com.edu.plataforma.dto.ErrorResponse;
import com.edu.plataforma.model.User;
import com.edu.plataforma.service.CartService;
import com.edu.plataforma.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartRestController {

    private final CartService cartService;
    private final UserService userService;

    public CartRestController(CartService cartService, UserService userService) {
        this.cartService = cartService;
        this.userService = userService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@RequestBody CheckoutRequest request, Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse(401, "Unauthorized", "Debes iniciar sesión para comprar", "/api/cart/checkout"));
        }

        String email = auth.getName();
        User user = userService.findByEmail(email).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(404, "Not Found", "Usuario no encontrado", "/api/cart/checkout"));
        }

        Map<String, Object> result = cartService.checkout(user, request.getItems());
        if (!(boolean) result.get("success")) {
            return ResponseEntity.badRequest().body(result);
        }
        return ResponseEntity.ok(result);
    }
}
