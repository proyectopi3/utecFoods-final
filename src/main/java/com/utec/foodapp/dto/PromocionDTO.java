package com.utec.foodapp.dto;

import java.math.BigDecimal;

public class PromocionDTO {
    private Long restauranteId;
    private String restauranteNombre;
    private String platoNombre;
    private BigDecimal platoPrecio;
    private String anchor;

    public PromocionDTO() {
    }

    public PromocionDTO(Long restauranteId, String restauranteNombre, String platoNombre, BigDecimal platoPrecio, String anchor) {
        this.restauranteId = restauranteId;
        this.restauranteNombre = restauranteNombre;
        this.platoNombre = platoNombre;
        this.platoPrecio = platoPrecio;
        this.anchor = anchor;
    }

    public Long getRestauranteId() {
        return restauranteId;
    }

    public void setRestauranteId(Long restauranteId) {
        this.restauranteId = restauranteId;
    }

    public String getRestauranteNombre() {
        return restauranteNombre;
    }

    public void setRestauranteNombre(String restauranteNombre) {
        this.restauranteNombre = restauranteNombre;
    }

    public String getPlatoNombre() {
        return platoNombre;
    }

    public void setPlatoNombre(String platoNombre) {
        this.platoNombre = platoNombre;
    }

    public BigDecimal getPlatoPrecio() {
        return platoPrecio;
    }

    public void setPlatoPrecio(BigDecimal platoPrecio) {
        this.platoPrecio = platoPrecio;
    }

    public String getAnchor() {
        return anchor;
    }

    public void setAnchor(String anchor) {
        this.anchor = anchor;
    }
}