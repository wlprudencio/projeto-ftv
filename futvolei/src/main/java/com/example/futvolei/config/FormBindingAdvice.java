package com.example.futvolei.config;

import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;

/**
 * Converte campos de texto vazios dos formulários em null.
 * Assim um campo opcional deixado em branco (ex.: telefone) não falha na validação @Pattern.
 */
@ControllerAdvice
public class FormBindingAdvice {

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }
}
