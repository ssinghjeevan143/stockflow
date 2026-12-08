package com.stockflow.service;

import com.stockflow.entity.Organization;
import com.stockflow.repository.OrganizationRepository;
import org.springframework.stereotype.Service;

@Service
public class OrganizationService {
    private final OrganizationRepository organizationRepository;

    public OrganizationService(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    public Organization createOrganization(String organizationName) {
        return organizationRepository.save(new Organization(organizationName));
    }
}
