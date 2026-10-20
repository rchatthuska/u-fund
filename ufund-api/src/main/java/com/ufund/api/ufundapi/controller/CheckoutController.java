package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.service.CheckoutIdentityGateway;
import com.ufund.api.ufundapi.service.CheckoutService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/basket")
public class CheckoutController {
    private final CheckoutService checkout;
    private final CheckoutIdentityGateway identity;

    public CheckoutController(CheckoutService checkout, CheckoutIdentityGateway identity) {
        this.checkout = checkout;
        this.identity = identity;
    }

    @PostMapping("/checkout")
    public ResponseEntity<String> checkout() {
        var helper = identity.currentHelperId();
        if (helper.isEmpty()) return ResponseEntity.status(401).body("Login required");
        try {
            checkout.checkout(helper.get());
            return ResponseEntity.ok("Checkout completed");
        } catch (CheckoutService.UnfundableException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Checkout failed");
        }
    }
}
