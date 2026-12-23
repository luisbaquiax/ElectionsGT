package com.luisbaquiax.electionsgt.modules.files.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.BusinessRuleException;

/** Solo las imágenes pueden ser públicas. */
public class FileNotPublishableException extends BusinessRuleException {

    public static final String CODE = "archivo-no-publicable";

    public FileNotPublishableException() {
        super(CODE, "Los documentos no se pueden publicar.");
    }
}
