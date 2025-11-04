package com.chronogroupdevelopment.pdf_extractor.service;

import java.io.IOException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.chronogroupdevelopment.pdf_extractor.api.dto.OrderDto;
import com.chronogroupdevelopment.pdf_extractor.domain.OrderDocument;
import com.chronogroupdevelopment.pdf_extractor.extract.Detector;
import com.chronogroupdevelopment.pdf_extractor.extract.PdfTextExtractor;
import com.chronogroupdevelopment.pdf_extractor.repo.OrderRepository;

import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor
public class PdfIngestService {
    private final OrderRepository repo;

    public OrderDto ingest(String fileName, byte[] bytes) throws IOException {
        String text = PdfTextExtractor.extract(bytes);

        var dto = OrderDto.builder()
                .sourceFileName(fileName)
                .order(OrderDto.Order.builder()
                        .externalIds(Detector.ids(text))
                        .price(Detector.price(text))
                        .build())
                .cargo(OrderDto.Cargo.builder()
                        .weightKg(Detector.weightKg(text))
                        .build())
                .route(OrderDto.Route.builder()
                        .distanceKm(Detector.distanceKm(text))
                        .stops(Detector.stopsBasic(text))
                        .build())
                .references(List.of()) // bővíthető
                .rawText(text)
                .build();

        // mentés
        var doc = mapToDoc(dto);
        doc = repo.save(doc);
        dto.setId(doc.getId());
        return dto;
    }

    private OrderDocument mapToDoc(OrderDto dto) {
        var doc = new OrderDocument();
        doc.setSourceFileName(dto.getSourceFileName());
        doc.setDetectedLanguage(dto.getDetectedLanguage());

        var order = new OrderDocument.Order();
        order.setExternalIds(dto.getOrder().getExternalIds());
        if (dto.getOrder().getPrice()!=null) {
            order.setPrice(new OrderDocument.Price(
                    dto.getOrder().getPrice().getAmount(),
                    dto.getOrder().getPrice().getCurrency()));
        }
        doc.setOrder(order);

        var cargo = new OrderDocument.Cargo();
        cargo.setWeightKg(dto.getCargo()!=null ? dto.getCargo().getWeightKg(): null);
        doc.setCargo(cargo);

        var route = new OrderDocument.Route();
        route.setDistanceKm(dto.getRoute()!=null ? dto.getRoute().getDistanceKm(): null);
        route.setStops(dto.getRoute()!=null ? dto.getRoute().getStops().stream().map(s -> {
            var st = new OrderDocument.Stop();
            st.setRole(s.getRole());
            st.setAddressLine(s.getAddressLine());
            st.setCity(s.getCity());
            st.setCountry(s.getCountry());
            return st;
        }).toList() : null);
        doc.setRoute(route);

        doc.setReferences(dto.getReferences());
        doc.setRawText(dto.getRawText());
        return doc;
    }
}
