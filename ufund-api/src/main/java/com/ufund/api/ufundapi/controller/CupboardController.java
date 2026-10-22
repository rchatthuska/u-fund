package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.NeedService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * Handles REST API requests for the Need resource
 * <p>
 * {@literal @}RestController Spring annotation identifies this class as a REST
 * API
 * request handler to the Spring framework
 *
 * @author Team 1A
 */
@RestController
@RequestMapping("/cupboard")
public class CupboardController {

    private final NeedService needService;
    private final AuthService authService;

    /**
     * Creates a REST API controller to respond to requests
     *
     * @param needService {@link NeedService service class} to interact with the
     *                    business
     *                    logic for needs.<br/>
     *                    This dependency is found and injected by Spring Framework
     * @param authService service used to check if the caller is the manager
     */
    public CupboardController(NeedService needService, AuthService authService) {
        this.needService = needService;
        this.authService = authService;
    }

    /**
     * Creates a {@linkplain Need Need} with the provided need object
     *
     * @param need {@link Need Need} to create
     * @return ResponseEntity with created {@link Need Need} object and HTTP status
     *         of CREATED<br/>
     *         ResponseEntity with HTTP status of BAD_REQUEST if the name is missing
     *         or empty<br/>
     *         ResponseEntity with HTTP status of CONFLICT if a {@link Need Need}
     *         with that name already exists<br/>
     *         ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR in case of
     *         internal issues
     */
    @PostMapping(consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<?> create(@RequestBody Need need) {
        try {
            if (need.getName() == null || need.getName().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiMessage.of("Need name is required"));
            }

            Optional<Need> created = needService.create(need);

            if (created.isEmpty()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(ApiMessage.of("A need named \"" + need.getName() + "\" already exists"));
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(created.get());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiMessage.of("Could not create need"));
        }
    }

    /**
     * Responds to the GET request for a {@linkplain Need Need} with the given id
     *
     * @param id The id used to locate the {@link Need Need}
     * @return ResponseEntity with a {@link Need Need} object and HTTP status of OK
     *         if found<br/>
     *         ResponseEntity with HTTP status of NOT_FOUND if not found<br/>
     *         ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR in case of
     *         internal issues
     */
    @GetMapping(value = "/{id}", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<?> get(@PathVariable long id) {
        try {
            Optional<Need> need = needService.get(id);
            if (need.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiMessage.of("Need not found"));
            }
            return ResponseEntity.ok(need.get());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiMessage.of("Could not load need"));
        }
    }

    /**
     * Handles GET requests to list all {@linkplain Need Needs}.
     * Fulfilled needs are only shown to the manager.
     * <p>
     * Example: Get all needs in the cupboard.
     * {@snippet :
     * GET http://localhost:8080/cupboard
     *}
     *
     * @param authorization token from the Authorization header (optional)
     * @return ResponseEntity with a list of {@link Need need} objects (maybe empty) and
     * HTTP status of 800 OK, or ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR in case of internal issues
     */

    @GetMapping(produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<?> list(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        try {
            var needs = hideFulfilledFromHelpers(authorization, needService.list());
            return new ResponseEntity<>(needs, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiMessage.of("Could not load needs"));
        }
    }


    /**
     * Handles GET requests to list a subset of all {@linkplain Need Needs} in the cupboard matching the string,
     * case-insensitive. Fulfilled needs are only shown to the manager.
     * <p>
     * E.g.: Find all needs that contain the text "Bl":
     * {@snippet :
     * GET http://localhost:8080/cupboard?name=Bl
     *}
     *
     * @param authorization token from the Authorization header (optional)
     * @param name Text parameter which contains the text used to find the {@link Need Needs}.
     * @return ResponseEntity Status 200 OK comes with a list of needs matching the string (possibly empty), while
     * ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR in case of internal issues
     */

    @GetMapping(produces = APPLICATION_JSON_VALUE, params = "name")
    public ResponseEntity<?> search(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam String name) {
        try {
            var needs = hideFulfilledFromHelpers(authorization, needService.search(name));
            return new ResponseEntity<>(needs, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiMessage.of("Could not search needs"));
        }
    }

    /**
     * Updates the {@linkplain Need Need} with the given id using the provided
     * {@linkplain Need Need} object, if it exists
     *
     * @param id   id of the {@link Need Need} to update
     * @param need {@link Need Need} containing the new values
     * @return ResponseEntity with updated {@link Need Need} object and HTTP status
     *         of OK if updated<br/>
     *         ResponseEntity with HTTP status of BAD_REQUEST if the name is missing
     *         or empty<br/>
     *         ResponseEntity with HTTP status of NOT_FOUND if not found<br/>
     *         ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR in case of
     *         internal issues
     *
     */
    @PutMapping(value = "/{id}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@PathVariable long id, @RequestBody Need need) {
        try{
            // empty name, will yield 400 error code
            if (need.getName() == null || need.getName().isBlank())
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiMessage.of("Need name is required"));

            Optional<Need> updateNeed = needService.update(id, need);

            // update success, will yield 200 
            if (updateNeed.isPresent())
                return ResponseEntity.ok(updateNeed.get());
            // id not exist, will yield 404 error code
            else
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiMessage.of("Need not found"));

        } catch (IllegalArgumentException e) {
            // mismatch with type of needs, will yield 400 error code
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiMessage.of("The type of a need cannot be changed"));
        } catch (Exception e) {
            // other weird errors, handles 500 error code
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiMessage.of("Could not update need"));
        }
    }

    /**
     * Deletes a {@linkplain Need Need} with the given id
     *
     * @param id id of the {@link Need Need} to be deleted
     * @return ResponseEntity HTTP status of OK if deleted<br/>
     *         ResponseEntity with HTTP status of NOT_FOUND if not found<br/>
     *         ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR in case of
     *         internal issues
     *
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable long id) {
        try {
            if (needService.delete(id)) {
                return ResponseEntity.ok().build();
            }

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiMessage.of("Need not found"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiMessage.of("Could not delete need"));
        }
    }

    /**
     * Removes fulfilled needs unless the caller is logged in as the manager.
     * Helpers and logged out users only see needs that still need funding.
     *
     * @param authorization value of the Authorization header
     * @param needs the needs to filter
     * @return all needs for the manager, otherwise only unfulfilled needs
     */
    private List<Need> hideFulfilledFromHelpers(String authorization, List<Need> needs) {
        String token = null;
        if (authorization != null && authorization.startsWith("Bearer ")) {
            token = authorization.substring(7).trim();
        }

        Optional<String> username = authService.getUsername(token);
        if (username.isPresent()
                && AuthService.MANAGER_ROLE.equals(authService.getRole(username.get()))) {
            return needs;
        }

        return needs.stream()
                .filter(need -> !need.isFulfilled())
                .toList();
    }
}
