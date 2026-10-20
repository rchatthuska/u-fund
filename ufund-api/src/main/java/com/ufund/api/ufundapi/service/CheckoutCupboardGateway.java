package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.Need;
import java.util.List;

/** Must validate and commit all updates as one atomic operation. */
public interface CheckoutCupboardGateway {
    record Change(long needId, Need updatedNeed) {}
    void applyAtomically(List<Change> changes);
}
