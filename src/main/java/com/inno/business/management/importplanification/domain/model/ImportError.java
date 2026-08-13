package com.inno.business.management.importplanification.domain.model;

import java.util.List;

public class ImportError {

    private final int ligneNumero;
    private final List<String> messages;

    public ImportError(int ligneNumero, List<String> messages) {
        this.ligneNumero = ligneNumero;
        this.messages = messages;
    }

    public int getLigneNumero() {
        return ligneNumero;
    }

    public List<String> getMessages() {
        return messages;
    }
}
