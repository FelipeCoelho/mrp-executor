package com.oncoprod.mrp.adapter.persistence;

import com.oncoprod.mrp.domain.model.Material;
import com.oncoprod.mrp.domain.port.MaterialRepository;
import com.oncoprod.mrp.domain.vo.MaterialCode;
import com.oncoprod.mrp.domain.vo.Price;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@QuarkusTest
@DisplayName("Material Repository Integration Tests")
class PanacheMaterialRepositoryIT {

    @Inject
    MaterialRepository repository;

    @Test
    @Transactional
    @DisplayName("Should save and retrieve material by code")
    void shouldSaveAndRetrieveMaterial() {
        var material = Material.create(
            MaterialCode.of("MAT001"),
            "Test Material",
            "ONCOLOGICOS",
            Price.ofBRL(BigDecimal.TEN),
            BigDecimal.ZERO
        );

        repository.save(material);
        var retrieved = repository.findByCode(MaterialCode.of("MAT001"));

        assertThat(retrieved)
            .isPresent()
            .get()
            .satisfies(m -> {
                assertThat(m.code()).isEqualTo(MaterialCode.of("MAT001"));
                assertThat(m.description()).isEqualTo("Test Material");
                assertThat(m.category()).isEqualTo("ONCOLOGICOS");
            });
    }

    @Test
    @Transactional
    @DisplayName("Should find all active materials")
    void shouldFindActiveMaterials() {
        var materials = repository.findActive();

        assertThat(materials)
            .allMatch(Material::isActive);
    }

    @Test
    @Transactional
    @DisplayName("Should find materials by category")
    void shouldFindMaterialsByCategory() {
        var material = Material.create(
            MaterialCode.of("MAT002"),
            "Category Material",
            "PULMONAR",
            Price.ofBRL(BigDecimal.valueOf(50)),
            BigDecimal.ZERO
        );

        repository.save(material);
        var found = repository.findByCategory("PULMONAR");

        assertThat(found)
            .isNotEmpty()
            .allMatch(m -> m.category().equals("PULMONAR"));
    }
}
