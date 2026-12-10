package com.placement.dsa.service.impl;

import com.placement.dsa.entity.Company;
import com.placement.dsa.repository.CompanyRepository;
import com.placement.dsa.service.CompanyService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    @Value("${app.cache.ttl-ms:45000}")
    private long cacheTtlMs = 45_000L;
    private final TtlCache<List<Company>> companiesCache = new TtlCache<>(() -> cacheTtlMs);

    public CompanyServiceImpl(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    @Override
    public List<Company> getAllCompanies() {
        return companiesCache.getOrLoad(() -> List.copyOf(companyRepository.findAll()));
    }

    @Override
    public Optional<Company> getCompanyById(Long id) {
        return getAllCompanies().stream()
                .filter(c -> c.getId() != null && c.getId().equals(id))
                .findFirst()
                .or(() -> companyRepository.findById(id));
    }

    @Override
    public Optional<Company> getCompanyBySlug(String slug) {
        if (slug == null) {
            return Optional.empty();
        }
        return getAllCompanies().stream()
                .filter(c -> slug.equals(c.getSlug()))
                .findFirst()
                .or(() -> companyRepository.findBySlug(slug));
    }

    @Override
    @Transactional
    public Company createOrUpdateCompany(Company company) {
        if (company.getSlug() == null && company.getName() != null) {
            company.setSlug(company.getName().toLowerCase().replaceAll("[^a-z0-9]+", "-"));
        }
        Company saved = companyRepository.save(company);
        companiesCache.invalidate();
        return saved;
    }

    @Override
    @Transactional
    public void deleteCompany(Long id) {
        companyRepository.deleteById(id);
        companiesCache.invalidate();
    }
}
