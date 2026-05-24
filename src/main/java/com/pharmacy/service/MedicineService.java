package com.pharmacy.service;

import com.pharmacy.entity.Medicine;
import com.pharmacy.repository.MedicineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class MedicineService {

    @Autowired
    private MedicineRepository medicineRepository;

    public List<Medicine> getAllMedicines() {
        return medicineRepository.findAll();
    }

    public Medicine saveMedicine(Medicine medicine) {
        return medicineRepository.save(medicine);
    }

    public void deleteMedicine(Long id) {
        medicineRepository.deleteById(id);
    }

    public List<Medicine> searchMedicine(String name) {
        return medicineRepository
            .findByNameContainingIgnoreCase(name);
    }

    public List<Medicine> getLowStockMedicines() {
        return medicineRepository.findByQuantityLessThanEqual(10);
    }

    public List<Medicine> getExpiringMedicines() {
        return medicineRepository.findByExpiryDateBefore(
            LocalDate.now().plusMonths(3));
    }
}