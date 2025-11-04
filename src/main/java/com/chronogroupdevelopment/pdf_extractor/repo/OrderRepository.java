package com.chronogroupdevelopment.pdf_extractor.repo;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.chronogroupdevelopment.pdf_extractor.domain.OrderDocument;

public interface OrderRepository extends MongoRepository<OrderDocument, String> {
}
