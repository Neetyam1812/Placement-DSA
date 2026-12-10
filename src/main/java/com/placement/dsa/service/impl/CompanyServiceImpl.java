package com.placement.dsa.service.impl;

import com.placement.dsa.entity.Company;
import com.placement.dsa.repository.CompanyRepository;
import com.placement.dsa.service.CompanyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyServiceImpl(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    @Override
    public List<Company> getAllCompanies() {
        return companyRepository.findAll();
    }

    @Override
    public Optional<Company> getCompanyById(Long id) {
        return companyRepository.findById(id);
    }

    @Override
    public Optional<Company> getCompanyBySlug(String slug) {
        return companyRepository.findBySlug(slug);
    }

    @Override
    @Transactional
    public Company createOrUpdateCompany(Company company) {
        if (company.getSlug() == null && company.getName() != null) {
            company.setSlug(company.getName().toLowerCase().replaceAll("[^a-z0-9]+", "-"));
        }
        return companyRepository.save(company);
    }

    @Override
    @Transactional
    public void deleteCompany(Long id) {
        companyRepository.deleteById(id);
    }
}
