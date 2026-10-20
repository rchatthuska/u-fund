package com.ufund.api.ufundapi.repository;

import java.util.List;

public interface FundingBasketRepository {

    List<Long> getBasket(long helperId);

    boolean contains(long helperId, long needId);

    void add(long helperId, long needId);

    boolean remove(long helperId, long needId);
}
