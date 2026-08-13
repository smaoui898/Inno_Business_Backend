package com.inno.business.management.importplanification.infrastructure.adapter.in.web.dto;

import java.util.List;

public record ImportErrorDto(
        int ligneNumero,
        List<String> messages) {

}
