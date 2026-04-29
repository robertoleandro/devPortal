package com.avazzy.devPortal.service;

import com.avazzy.devPortal.dto.ApiImportRequest;
import com.avazzy.devPortal.dto.ApiItemDto;
import com.avazzy.devPortal.entity.ApiRegistration;
import com.avazzy.devPortal.repository.ApiRegistryRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApiRegistryService {

    private final ApiRegistryRepository repository;

    public ApiRegistryService(ApiRegistryRepository apiRegistryRepository) {
        this.repository = apiRegistryRepository;
    }

    public List<ApiRegistration> findAll() {
        return repository.findAll();
    }

    public ApiRegistration save(ApiRegistration registration) {
        return repository.save(registration);
    }

    @Transactional // Garante que, se uma falhar, nada seja salvo (atomaticidade)
    public void importApis(ApiImportRequest importRequest) {
        for (ApiItemDto item : importRequest.items()) {
            ApiRegistration entity = new ApiRegistration(
                    item.system(),
                    item.apiName(),
                    item.url(),
                    LocalDate.now().plusDays(item.daysToExpiration()), // Cálculo automático da data
                    "ACTIVE"
            );
            repository.save(entity);
        }
    }
}

