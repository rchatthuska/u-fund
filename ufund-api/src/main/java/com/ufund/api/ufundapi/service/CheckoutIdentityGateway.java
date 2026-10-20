package com.ufund.api.ufundapi.service;

import java.util.Optional;

/** Integration point for the team's authentication implementation. */
public interface CheckoutIdentityGateway {
    Optional<String> currentHelperId();
}
