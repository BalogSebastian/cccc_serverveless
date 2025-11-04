package com.chronogroupdevelopment.pdf_extractor.api.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class OrderDto {
    private String id;
    private String sourceFileName;
    private String detectedLanguage;

    private Order order;
    private Cargo cargo;
    private Route route;
    private List<String> references;

    private String rawText; // opcionális: dev módban hasznos

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Order {
        private List<String> externalIds;
        private String client;
        private String carrier;
        private Price price;
        private String paymentTerms;
    }
    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Price {
        private BigDecimal amount;
        private String currency;
    }
    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Cargo {
        private Double weightKg;
        private String packages;
        private String notes;
    }
    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Route {
        private Integer distanceKm;
        private Integer emptyKm;
        private List<Stop> stops;
    }
    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Stop {
        private String role;
        private String name;
        private String addressLine;
        private String city;
        private String country;
        private TimeWindow window;
    }
    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class TimeWindow {
        private OffsetDateTime from;
        private OffsetDateTime to;
    }
}
