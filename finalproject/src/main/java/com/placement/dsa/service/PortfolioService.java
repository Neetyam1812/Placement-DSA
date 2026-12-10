package com.placement.dsa.service;

import com.placement.dsa.dto.PortfolioDto;

public interface PortfolioService {
    PortfolioDto getPortfolioByUserId(Long userId);
    PortfolioDto getPortfolioByUsername(String username);
}
