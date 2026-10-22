package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.entity.BasketRequest;
import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.service.FundingBasketService;
import com.ufund.api.ufundapi.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@RestController
@RequestMapping("/basket")
public class FundingBasketController {

    private final FundingBasketService fundingBasketService;

    private final AuthService authService;

    public FundingBasketController(FundingBasketService fundingBasketService, 
        AuthService authService) {
        this.fundingBasketService = fundingBasketService;
        this.authService = authService;
    }
    @GetMapping
    public  ResponseEntity<?> get(@RequestHeader (value = "Authorization", required = false)
    String authorization){
        try{
            Optional<String>username = getHelper(authorization);

            //401, not logged in as a helper
            if (username. isEmpty()){
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiMessage.of("Helper login required"));
            }
            //200, the helper's basket(can be empty)
            return ResponseEntity.ok(fundingBasketService.getBasket(username.get()));
        } catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiMessage.of("Could not load basket"));
        }
    }

    /**
     * Gets how much the helper wants to give to each need in their basket.
     *
     * @param authorization token from the Authorization header
     * @return 200 with a map of need ID to amount (items, dollars or hours),
     *         401 if not logged in as a helper
     */
    @GetMapping("/amounts")
    public ResponseEntity<?> amounts(@RequestHeader(value = "Authorization", required = false)
    String authorization) {
        try {
            Optional<String> username = getHelper(authorization);

            // 401, not logged in as a helper
            if (username.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiMessage.of("Helper login required"));
            }

            // 200, amount for each need in the basket (can be empty)
            return ResponseEntity.ok(fundingBasketService.getAmounts(username.get()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiMessage.of("Could not load basket"));
        }
    }

    /**
     * Adds a need to the helper's basket, or adds more to it if it is already there.
     *
     * @param authorization token from the Authorization header
     * @param needId the need being added
     * @param request optional body with the amount; no amount means whatever is still needed
     * @return 200 with the need if added,
     *         400 if the amount is not allowed or more than the need still requires,
     *         401 if not logged in as a helper,
     *         404 if the need does not exist,
     *         409 if the basket already covers everything still needed,
     *         500 for other problems. Errors have a body like {"message": "..."}
     */
    @PostMapping("/{needId}")
    public ResponseEntity<?> add(@RequestHeader(value = "Authorization", required = false)
    String authorization, @PathVariable long needId,
    @RequestBody(required = false) BasketRequest request){
        try{
            Optional<String> username = getHelper(authorization);

            // 401, not logged in as a helper
            if (username.isEmpty()){
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiMessage.of("Helper login required"));
            }

            Double amount = request == null ? null : request.amount();
            Optional<Need> addedBasket = fundingBasketService.addNeed(username.get(), needId, amount);

            // 200, added need to basket
            if (addedBasket.isPresent()){
                return ResponseEntity.ok(addedBasket.get());
            } else {
                // 404, not found
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiMessage.of("Need not found"));
            }

        } catch (IllegalStateException e){
            // 409, basket already covers everything still needed
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiMessage.of(Objects.requireNonNullElse(e.getMessage(), "Need already in basket")));
        } catch (IllegalArgumentException e){
            // 400, amount not allowed or need not available for funding
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiMessage.of(Objects.requireNonNullElse(e.getMessage(), "Need is not available to fund")));
        } catch (Exception e){
            // 500 for other issues
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiMessage.of("Could not add need to basket"));
        }
    }

    @DeleteMapping ("/{needId}")
    public ResponseEntity<?> remove(@RequestHeader (value = "Authorization", required =false)
    String authorization, @PathVariable long needId){
        Optional <String> username = getHelper(authorization);

        //401 not logged in as a helper
        if(username.isEmpty()){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiMessage.of("Helper login required"));
        }
        if(needId <= 0){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiMessage.of("Invalid need id"));
        }
        boolean removed = fundingBasketService.removeNeed(username.get(), needId);
        return removed
                ? new ResponseEntity<>(HttpStatus.OK)
                : ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiMessage.of("Need is not in your basket"));
    }

    @GetMapping(params = "name")
    public  ResponseEntity<?> search(@RequestHeader (value = "Authorization", required = false)
    String authorization, @RequestParam("name") String need){
        
            Optional<String>username = getHelper(authorization);

            //401, not logged in as a helper
            if (username. isEmpty()){
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiMessage.of("Helper login required"));
            }
            if(need == null || need.trim().isEmpty()){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiMessage.of("Search text is required"));
            }
            List<Need> results = fundingBasketService.searchBasket(username.get(), need);
            return new ResponseEntity<>(results, HttpStatus.OK);
       
    }
    /**
     * Finds the helper who sent the request, using the login token in the
     * "Authorization: Bearer token" header. Each helper's basket is stored
     * under their username, so this decides whose basket is used.
     *
     * @param authorization value of the Authorization header
     * @return the helper's username, or empty if the token is missing, unknown,
     *         or belongs to the manager (managers do not have a basket)
     */
    private Optional<String> getHelper(String authorization){
        String token = null;
        if(authorization != null && authorization.startsWith("Bearer ")){
            token = authorization.substring(7).trim();
        }
        Optional <String> username = authService.getUsername(token);
        
        if(username.isEmpty()
            || !AuthService.HELPER_ROLE.equals(authService.getRole(username.get()))){
            return Optional.empty();
        }
        return username;
    }
}
