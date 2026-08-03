package com.example.pharmacyredis.controller;

import com.example.pharmacyredis.dto.ImportRequest;
import com.example.pharmacyredis.dto.MedicineUpdateRequest;
import com.example.pharmacyredis.dto.SaleResult;
import com.example.pharmacyredis.dto.SellRequest;
import com.example.pharmacyredis.entity.Medicine;
import com.example.pharmacyredis.service.MedicineImportService;
import com.example.pharmacyredis.service.MedicineSaleService;
import com.example.pharmacyredis.service.MedicineService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {

    private final MedicineService medicineService;
    private final MedicineImportService importService;
    private final MedicineSaleService saleService;

    public MedicineController(
            MedicineService medicineService,
            MedicineImportService importService,
            MedicineSaleService saleService) {
        this.medicineService = medicineService;
        this.importService = importService;
        this.saleService = saleService;
    }

    @GetMapping
    public List<Medicine> getAll() {
        return medicineService.getAllMedicines();
    }

    @GetMapping("/{id}")
    public Medicine getById(@PathVariable Long id) {
        return medicineService.getMedicineById(id);
    }

    @PutMapping("/{id}")
    public Medicine update(@PathVariable Long id, @Valid @RequestBody MedicineUpdateRequest request) {
        Medicine medicine = new Medicine();
        medicine.setId(id);
        medicine.setName(request.name());
        medicine.setPrice(request.price());
        medicine.setStock(request.stock());
        return medicineService.updateMedicine(medicine);
    }

    @PostMapping("/{id}/import")
    public Medicine importStock(@PathVariable Long id, @Valid @RequestBody ImportRequest request) {
        return importService.importMedicine(id, request.quantity());
    }

    @PostMapping("/{id}/sell")
    public SaleResult sell(@PathVariable Long id, @Valid @RequestBody SellRequest request) {
        return saleService.sellMedicine(id, request.quantity(), request.employee());
    }

    @PostMapping("/{id}/stock/reset")
    public Medicine resetStock(@PathVariable Long id, @RequestParam(defaultValue = "1") int stock) {
        return medicineService.resetStock(id, stock);
    }

    @PostMapping("/{id}/sell/demo-concurrent")
    public ResponseEntity<List<SaleResult>> demoConcurrentSell(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int quantity) {

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            CompletableFuture<SaleResult> employeeA = CompletableFuture.supplyAsync(
                    () -> saleService.sellMedicine(id, quantity, "Nhân viên A"), executor);
            CompletableFuture<SaleResult> employeeB = CompletableFuture.supplyAsync(
                    () -> saleService.sellMedicine(id, quantity, "Nhân viên B"), executor);

            return ResponseEntity.ok(List.of(employeeA.join(), employeeB.join()));
        } finally {
            executor.shutdown();
        }
    }
}
