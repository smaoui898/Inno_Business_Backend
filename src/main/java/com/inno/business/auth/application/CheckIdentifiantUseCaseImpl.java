package com.inno.business.auth.application;

import com.inno.business.auth.domain.port.in.CheckIdentifiantUseCase;
import com.inno.business.auth.domain.port.out.CompanyRepositoryPort;

public class CheckIdentifiantUseCaseImpl implements CheckIdentifiantUseCase {

    private final CompanyRepositoryPort companyRepository;

    public CheckIdentifiantUseCaseImpl(CompanyRepositoryPort companyRepository) {
        this.companyRepository = companyRepository;
    }

    @Override
    public boolean isTaken(String identifiant) {
        return companyRepository.existsByIdentifiantUnique(identifiant);
    }
}