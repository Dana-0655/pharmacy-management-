package com.pharmacy.service;

import com.pharmacy.entity.Sale;
import com.pharmacy.entity.SaleItem;
import com.pharmacy.repository.MedicineRepository;
import com.pharmacy.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class SaleService {

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Transactional
    public Sale saveSale(Sale sale) {
        for (SaleItem item : sale.getSaleItems()) {
            var medicine = item.getMedicine();
            medicine.setQuantity(
                medicine.getQuantity() - item.getQuantity());
            medicineRepository.save(medicine);
        }
        return saleRepository.save(sale);
    }

    @Transactional(readOnly = true)
    public List<Sale> getAllSales() {
        return saleRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Sale> getSalesByDateRange(
            LocalDateTime start, LocalDateTime end) {
        return saleRepository.findBySaleDateBetween(start, end);
    }

    @Transactional(readOnly = true)
    public Double getTotalRevenue() {
        return saleRepository.findAll()
            .stream()
            .mapToDouble(s -> s.getTotalAmount() != null
                ? s.getTotalAmount() : 0.0)
            .sum();
    }

    @Transactional(readOnly = true)
    public long getTodaySalesCount() {
        LocalDateTime startOfDay = LocalDateTime.now()
            .toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        return saleRepository
            .findBySaleDateBetween(startOfDay, endOfDay)
            .size();
    }
}