package com.example.pharmacyredis.service;

import com.example.pharmacyredis.dto.SaleResult;
import com.example.pharmacyredis.entity.Medicine;
import com.example.pharmacyredis.exception.MedicineNotFoundException;
import com.example.pharmacyredis.repository.MedicineRepository;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Service
public class MedicineSaleService {

    private static final Logger log = LoggerFactory.getLogger(MedicineSaleService.class);

    private final RedissonClient redissonClient;
    private final MedicineRepository repository;
    private final TransactionTemplate transactionTemplate;
    private final CacheManager cacheManager;

    public MedicineSaleService(
            RedissonClient redissonClient,
            MedicineRepository repository,
            TransactionTemplate transactionTemplate,
            CacheManager cacheManager) {
        this.redissonClient = redissonClient;
        this.repository = repository;
        this.transactionTemplate = transactionTemplate;
        this.cacheManager = cacheManager;
    }

    public SaleResult sellMedicine(Long medicineId, int quantity, String employee) {
        String lockKey = "lock:medicine:" + medicineId;
        RLock lock = redissonClient.getLock(lockKey);
        boolean acquired = false;

        try {
            acquired = lock.tryLock(3, 5, TimeUnit.SECONDS);
            if (!acquired) {
                return new SaleResult(false, employee,
                        "Không lấy được lock trong 3 giây, vui lòng thử lại", null);
            }

            log.info("{} đã lấy lock {}", employee, lockKey);

            SaleResult result = Objects.requireNonNull(transactionTemplate.execute(status -> {
                Medicine medicine = repository.findById(medicineId)
                        .orElseThrow(() -> new MedicineNotFoundException(medicineId));

                // Cố ý ngủ ngắn để dễ quan sát hai luồng cạnh tranh lock trong bài demo.
                sleep(800);

                if (medicine.getStock() < quantity) {
                    return new SaleResult(false, employee,
                            "Hết hàng hoặc số lượng tồn không đủ", medicine.getStock());
                }

                medicine.setStock(medicine.getStock() - quantity);
                repository.saveAndFlush(medicine);
                return new SaleResult(true, employee,
                        "Mua thuốc thành công", medicine.getStock());
            }));

            Cache medicinesCache = cacheManager.getCache("medicines");
            if (medicinesCache != null) {
                medicinesCache.evict(medicineId);
            }

            return result;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return new SaleResult(false, employee, "Luồng xử lý bị gián đoạn", null);
        } finally {
            if (acquired && lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("{} đã nhả lock {}", employee, lockKey);
            }
        }
    }

    private void sleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Luồng demo bị gián đoạn", exception);
        }
    }
}
