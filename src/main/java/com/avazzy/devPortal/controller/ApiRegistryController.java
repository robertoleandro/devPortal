package com.avazzy.devPortal.controller;

import com.avazzy.devPortal.dto.ApiImportRequest;
import com.avazzy.devPortal.entity.ApiRegistration;
import com.avazzy.devPortal.service.ApiRegistryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/registries")
public class ApiRegistryController {

    ApiRegistryService registryService;

    public ApiRegistryController(ApiRegistryService registryService) {
        this.registryService = registryService;
    }

    @GetMapping
    public List<ApiRegistration> getAllRegistries() {
        return registryService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiRegistration createRegistry(@Valid @RequestBody  ApiRegistration registration) {
        return registryService.save(registration);
    }

    @PostMapping(value = "/import", consumes = MediaType.APPLICATION_XML_VALUE)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void importFromXml(@RequestBody ApiImportRequest request) {
        registryService.importApis(request);
    }
}

