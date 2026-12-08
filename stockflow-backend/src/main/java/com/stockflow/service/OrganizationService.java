package com.stockflow.service;

import com.stockflow.entity.Organization;
import com.stockflow.repository.OrganizationRepository;
import org.aspectj.weaver.ast.Or;
import org.springframework.stereotype.Service;

@Service
public class OrganizationService {

    private  final OrganizationRepository organizationRepository;
    public OrganizationService(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;

    }
    private Organization createOrganization(String organizationName){
        Organization organization = new Organization(organizationName);

        return organizationRepository.save(organization);
    }
}
