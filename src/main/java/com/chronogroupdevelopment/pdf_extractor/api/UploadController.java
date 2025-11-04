package com.chronogroupdevelopment.pdf_extractor.api;

import com.chronogroupdevelopment.pdf_extractor.api.dto.OrderDto;
import com.chronogroupdevelopment.pdf_extractor.repo.OrderRepository;
import com.chronogroupdevelopment.pdf_extractor.service.PdfIngestService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UploadController {
    private final PdfIngestService service;
    private final OrderRepository repo;

    @PostMapping(value="/upload", consumes= MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<OrderDto> upload(@RequestPart("file") MultipartFile file) throws Exception {
        var dto = service.ingest(file.getOriginalFilename(), file.getBytes());
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<?> get(@PathVariable String id) {
        return repo.findById(id).<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/orders")
    public ResponseEntity<?> list() {
        return ResponseEntity.ok(repo.findAll());
    }
}
