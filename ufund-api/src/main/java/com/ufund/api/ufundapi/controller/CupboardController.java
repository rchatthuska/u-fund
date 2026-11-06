package com.ufund.api.ufundapi.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.controller.exceptions.BadRequestException;
import com.ufund.api.ufundapi.controller.exceptions.ConflictException;
import com.ufund.api.ufundapi.controller.exceptions.NotFoundException;
import com.ufund.api.ufundapi.controller.exceptions.UnauthorizedException;
import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.NeedService;

/**
 * Handles REST API requests for the Need resource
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
     *                    business logic for needs.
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
     * @return CREATED with the created {@link Need Need}
     */
    @PostMapping(consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Need> create(@RequestBody Need need) {
        if (need.getName() == null || need.getName().isBlank()) {
            throw new BadRequestException("Need name is required");
        }

        Need created = needService.create(need)
                .orElseThrow(() -> new ConflictException(
                        "A need named \"" + need.getName() + "\" already exists"));

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Responds to the GET request for a {@linkplain Need Need} with the given id
     *
     * @param id The id used to locate the {@link Need Need}
     * @return OK with the {@link Need Need} if found
     */
    @GetMapping(value = "/{id}", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Need> get(@PathVariable long id) {
        Need need = needService.get(id)
                .orElseThrow(() -> new NotFoundException("Need not found"));

        return ResponseEntity.ok(need);
    }

    /**
     * Handles GET requests to list all {@linkplain Need Needs}.
     * Fulfilled needs are only shown to the manager.
     *
     * @param authorization token from the Authorization header (optional)
     * @return OK with a list of {@link Need need} objects (maybe empty)
     */
    @GetMapping(produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Need>> list(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        List<Need> needs = hideFulfilledFromHelpers(authorization, needService.list());

        return ResponseEntity.ok(needs);
    }

    /**
     * Handles GET requests to list a subset of all {@linkplain Need Needs} in the
     * cupboard matching the string, case-insensitive.
     * Fulfilled needs are only shown to the manager.
     *
     * @param authorization token from the Authorization header (optional)
     * @param name          Text parameter which contains the text used to find the
     *                      {@link Need Needs}.
     * @return OK with a list of needs matching the string (possibly empty)
     */
    @GetMapping(produces = APPLICATION_JSON_VALUE, params = "name")
    public ResponseEntity<List<Need>> search(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam String name) {
        List<Need> needs = hideFulfilledFromHelpers(authorization, needService.search(name));
        return ResponseEntity.ok(needs);
    }

    /**
     * Updates the {@linkplain Need Need} with the given id using the provided
     * {@linkplain Need Need} object, if it exists
     *
     * @param id   id of the {@link Need Need} to update
     * @param need {@link Need Need} containing the new values
     * @return OK with the updated {@link Need Need}
     */
    @PutMapping(value = "/{id}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Need> update(@PathVariable long id, @RequestBody Need need) {
        if (need.getName() == null || need.getName().isBlank()) {
            throw new BadRequestException("Need name is required");
        }

        Need updated = needService.update(id, need)
                .orElseThrow(() -> new NotFoundException("Need not found"));

        return ResponseEntity.ok(updated);
    }

    /**
     * Deletes a {@linkplain Need Need} with the given id
     *
     * @param id id of the {@link Need Need} to be deleted
     * @return OK if deleted
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable long id) {

        String token = null;
        if (authorization != null && authorization.startsWith("Bearer ")) {
            token = authorization.substring(7).trim();
        }

        var username = authService.getUsername(token);
        if (username.isPresent()
                && AuthService.MANAGER_ROLE.equals(authService.getRole(username.get()))) {
            throw new UnauthorizedException("you cant do that........");
        }

        if (!needService.delete(id)) {
            throw new NotFoundException("Need not found");
        }

        return ResponseEntity.ok().build();
    }

    /**
     * Removes fulfilled needs unless the caller is logged in as the manager.
     * Helpers and logged out users only see needs that still need funding.
     */
    private List<Need> hideFulfilledFromHelpers(String authorization, List<Need> needs) {
        String token = null;
        if (authorization != null && authorization.startsWith("Bearer ")) {
            token = authorization.substring(7).trim();
        }

        var username = authService.getUsername(token);
        if (username.isPresent()
                && AuthService.MANAGER_ROLE.equals(authService.getRole(username.get()))) {
            return needs;
        }

        return needs.stream()
                .filter(need -> !need.isFulfilled())
                .toList();
    }
}
