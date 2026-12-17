package com.luisbaquiax.electionsgt.modules;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

class ArquitecturaTest {

    @Test
    void verificaYDocumentaLosModulos() {
        ApplicationModules modulos = ApplicationModules.of(ElectionsGtApplication.class);

        modulos.verify();
        new Documenter(modulos).writeDocumentation();
    }
}
