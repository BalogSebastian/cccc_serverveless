package com.chronogroupdevelopment.pdf_extractor.domain;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.*;

@Document("orders")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class OrderDocument {
    @Id
    private String id;

    private String sourceFileName;
    private String detectedLanguage;

    private Order order;
    private Cargo cargo;
    private Route route;

    private List<String> references;   // pl. "Transporeon x", "CMR", stb.
    private String rawText;

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Order {
        private List<String> externalIds; // többféle "Order No / Fuvarszám / Ref"
        private String client;
        private String carrier;
        private Price price;
        private String paymentTerms;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Price {
        private BigDecimal amount;
        private String currency; // "EUR" stb.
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
        private String role; // pickup | delivery
        private String name;
        private String addressLine; // teljes sor, ha nincs bontva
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
