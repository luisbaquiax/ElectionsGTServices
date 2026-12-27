package com.luisbaquiax.adminelectoralservice.modules;

import com.luisbaquiax.adminelectoralservice.AdminElectoralServiceApplication;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class ArquitecturaTest {

    @Test
    void verificaYDocumentaLosModulos() {
        ApplicationModules modulos = ApplicationModules.of(AdminElectoralServiceApplication.class);

        modulos.verify();
        new Documenter(modulos).writeDocumentation();
    }

    /** Las públicas lo son por estar en paquetes separados, no para usarse desde otras capas. */
    @Test
    void soloLaPersistenciaUsaSusPropiasClases() {
        JavaClasses clases = new ClassFileImporter()
                .withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackagesOf(AdminElectoralServiceApplication.class);

        noClasses()
                .that().resideOutsideOfPackage("..infrastructure.persistence..")
                .should().dependOnClassesThat()
                .resideInAPackage("..infrastructure.persistence..")
                .check(clases);
    }
}
