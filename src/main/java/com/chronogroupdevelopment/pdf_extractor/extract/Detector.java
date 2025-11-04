package com.chronogroupdevelopment.pdf_extractor.extract;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.*;
import com.chronogroupdevelopment.pdf_extractor.api.dto.OrderDto;

public final class Detector {
    private Detector(){}

    // ID-k: sokféle kulcsszó + azonosító formátum
    private static final Pattern ID_LINE = Pattern.compile(
            "(?i)(?:fuvar\\s*(?:sz\\.|#|:)|order(?:\\s*(?:no\\.|number))?|booking|pozíciószám|ref(?:erence)?|transporeon(?:-?id)?)\\s*[:#]?\\s*([A-Z0-9_\\-/]+)"
    );

    private static final Pattern PRICE = Pattern.compile(
            "(?i)(?:rate|ár|agreed\\s*price|fuvardíj|price)\\s*[:=]?\\s*([€$£]?\\s?[0-9][0-9\\s\\.,]*)(?:\\s*(EUR|USD|GBP|HUF))?"
    );

    private static final Pattern WEIGHT = Pattern.compile(
            "(?i)(?:súly|weight)\\s*[:=]?\\s*([0-9][0-9\\.,]*)\\s*(kg|kilogram)"
    );

    private static final Pattern DIST = Pattern.compile(
            "(?i)(?:távolság|distance)\\s*[:=]?\\s*([0-9][0-9\\.,]*)\\s*km"
    );

    // nagyon egyszerű pickup/delivery blokkok (bővíthető)
    private static final Pattern STOP = Pattern.compile(
            "(?ims)(?:felrakó|collection|loading|pickup)\\s*\\n([^\\n]+)|(?:lerak[oó]|delivery|unloading|drop-?off)\\s*\\n([^\\n]+)"
    );

    public static List<String> ids(String text) {
        Set<String> ids = new LinkedHashSet<>();
        Matcher m = ID_LINE.matcher(text);
        while (m.find()) {
            String id = m.group(1);
            if (id != null && id.length() >= 4) ids.add(id.trim());
        }
        return new ArrayList<>(ids);
    }

    public static OrderDto.Price price(String text) {
        Matcher m = PRICE.matcher(text);
        if (m.find()) {
            String raw = m.group(1).replaceAll("\\s","").replace(",", ".");
            String ccy = Optional.ofNullable(m.group(2)).orElse("EUR").toUpperCase(Locale.ROOT);
            // csak számok és pont
            String num = raw.replaceAll("[^0-9.]", "");
            try {
                return OrderDto.Price.builder()
                        .amount(new BigDecimal(num))
                        .currency(ccy)
                        .build();
            } catch (Exception ignored) {}
        }
        return null;
    }

    public static Double weightKg(String text) {
        Matcher m = WEIGHT.matcher(text);
        if (m.find()) {
            String num = m.group(1).replace(" ", "").replace(",", ".");
            try { return Double.parseDouble(num); } catch (Exception ignored) {}
        }
        return null;
    }

    public static Integer distanceKm(String text) {
        Matcher m = DIST.matcher(text);
        if (m.find()) {
            String num = m.group(1).replace(" ", "").replace(",", ".");
            try { return (int)Math.round(Double.parseDouble(num)); } catch (Exception ignored) {}
        }
        return null;
    }

    public static List<OrderDto.Stop> stopsBasic(String text) {
        List<OrderDto.Stop> out = new ArrayList<>();
        Matcher m = STOP.matcher(text);
        while (m.find()) {
            String pick = m.group(1);
            String drop = m.group(2);
            if (pick != null) {
                out.add(OrderDto.Stop.builder()
                        .role("pickup").addressLine(pick.trim()).build());
            }
            if (drop != null) {
                out.add(OrderDto.Stop.builder()
                        .role("delivery").addressLine(drop.trim()).build());
            }
        }
        return out;
    }
}
