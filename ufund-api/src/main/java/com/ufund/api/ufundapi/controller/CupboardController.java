package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.service.NeedService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * Handles REST API requests for the Need resource
 * <p>
 * {@literal @}RestController Spring annotation identifies this class as a REST API
 * request handler to the Spring framework
 *
 * @author Dylan Masters, Maksim Straus
 */
@RestController
@RequestMapping("/cupboard")
public class CupboardController {

    private final NeedService needService;

    /**
     * Creates a REST API controller to respond to requests
     *
     * @param needService {@link NeedService service class} to interact with the business
     *                    logic for needs.<br/>
     *                    This dependency is found and injected by Spring Framework
     */
    public CupboardController(NeedService needService) {
        this.needService = needService;
    }

    /**
     * Creates a {@linkplain Need Need} with the provided need object
     *
     * @param need {@link Need Need} to create
     * @return ResponseEntity with created {@link Need Need} object and HTTP status of CREATED<br/>
     * ResponseEntity with HTTP status of BAD_REQUEST if the name is missing or empty<br/>
     * ResponseEntity with HTTP status of CONFLICT if a {@link Need Need} with that name already exists<br/>
     * ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR in case of internal issues
     */
    @PostMapping(consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Need> create(@RequestBody Need need) {
        try {
            if (need.getName() == null || need.getName().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }

            Optional<Need> created = needService.create(need);

            if (created.isEmpty()) {
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(created.get());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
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
    @GetMapping(produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Need> get(@RequestParam long id) {
        try {
            Optional<Need> need = needService.get(id);
            if (need.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(need.get());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
