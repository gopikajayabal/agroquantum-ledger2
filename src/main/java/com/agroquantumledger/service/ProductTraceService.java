package com.agroquantumledger.service;

import com.agroquantumledger.dto.ProductTraceDto;

public interface ProductTraceService {
    ProductTraceDto trace(String productCode);
}
