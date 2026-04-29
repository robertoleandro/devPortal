package com.avazzy.devPortal.repository;

import com.avazzy.devPortal.entity.ApiRegistration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ApiRegistryRepository extends JpaRepository<ApiRegistration, UUID> {
}

