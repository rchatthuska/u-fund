package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.service.FundingBasketService;
import com.ufund.api.ufundapi.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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
    public  ResponseEntity<List<Need>> get(@RequestHeader (value = "Authorization", required = false)
    String authorization){
        try{
            Optional<String>username = getHelper(authorization);

            //401, not logged in as a helper
            if (username. isEmpty()){
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();            
            }
            //200, the helper's basket(can be empty)
            return ResponseEntity.ok(fundingBasketService.getBasket(username.get()));
        } catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/{needId}")
    public ResponseEntity<Need> add(@RequestHeader(value = "Authorization", required = false)
    String authorization, @PathVariable long needId){
        try{
            String token = null;
            if (authorization != null && authorization.startsWith("Bearer ")){
                token = authorization.substring(7).trim();
            }

            Optional<String> username = authService.getUsername(token);

            // 401, not logged in 
            if (username.isEmpty()){
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            // 401, logged in, not helper
            if (!AuthService.HELPER_ROLE.equals(authService.getRole(username.get()))){
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            Optional<Need> addedBasket = fundingBasketService.addNeed(username.get(), needId);

            // 200, added need to basket
            if (addedBasket.isPresent()){
                return ResponseEntity.ok(addedBasket.get());
            } else {
                // 404, not found
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

        } catch (IllegalStateException e){
            // 409, in basket already
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (IllegalArgumentException e){
            // 400, need not available for funding
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e){
            // 500 for other issues
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping ("/{needId}")
    public ResponseEntity<?> remove(@RequestHeader (value = "Authorization", required =false)
    String authorization, @PathVariable long needId){
        Optional <String> username = getHelper(authorization);

        //401 not logged in as a helper
        if(username.isEmpty()){
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        if(needId <= 0){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        boolean removed = fundingBasketService.removeNeed(username.get(), needId);
        return removed
                ? new ResponseEntity<>(HttpStatus.OK)
                : new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @GetMapping(params = "need")
    public  ResponseEntity<List<Need>> search(@RequestHeader (value = "Authorization", required = false)
    String authorization, @RequestParam  String need){
        
            Optional<String>username = getHelper(authorization);

            //401, not logged in as a helper
            if (username. isEmpty()){
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);          
            }
            if(need == null || need.trim().isEmpty()){
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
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
