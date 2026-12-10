package com.placement.dsa.service;

import com.placement.dsa.entity.Company;

import java.util.List;
import java.util.Optional;

public interface CompanyService {
    List<Company> getAllCompanies();
    Optional<Company> getCompanyById(Long id);
    Optional<Company> getCompanyBySlug(String slug);
    Company createOrUpdateCompany(Company company);
    void deleteCompany(Long id);
}
