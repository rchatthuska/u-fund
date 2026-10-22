package com.ufund.api.ufundapi.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * The optional body the UI sends to POST /basket/{needId}
 * <p>
 * Other fields are ignored, so the UI can still send the whole need.
 *
 * @param amount items, dollars or hours to give; null means whatever is still
 *               needed
 *
 * @author Team 1A
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record BasketRequest(Double amount) {
}
