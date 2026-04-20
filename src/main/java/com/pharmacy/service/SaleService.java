package com.pharmacy.service;

import com.pharmacy.repository.SaleRepository;
import org.springframework.stereotype.Service;

@Service
public class SaleService {
    private final SaleRepository saleRepository;
    
    public SaleService(SaleRepository saleRepository) {
        this.saleRepository = saleRepository;
    }
}

