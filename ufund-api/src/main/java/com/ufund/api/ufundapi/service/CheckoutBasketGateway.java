package com.ufund.api.ufundapi.service;

import java.util.List;

/** Integration point for the team's funding basket implementation. */
public interface CheckoutBasketGateway {
    /** The requested funding amount/quantity for one need. */
    record Entry(long needId, double amount) {}
    List<Entry> entries(String helperId);
    void clear(String helperId);
}
