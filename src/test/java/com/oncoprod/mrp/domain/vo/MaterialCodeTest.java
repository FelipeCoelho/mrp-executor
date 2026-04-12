package com.oncoprod.mrp.domain.vo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Material Code Value Object Tests")
class MaterialCodeTest {

    @Test
    @DisplayName("Should create valid material code with uppercase normalization")
    void shouldCreateValidMaterialCode() {
        var code = MaterialCode.of("abc123");
        assertThat(code.value()).isEqualTo("ABC123");
    }

    @Test
    @DisplayName("Should throw exception when code is null")
    void shouldThrowExceptionWhenNull() {
        assertThatNullPointerException()
            .isThrownBy(() -> new MaterialCode(null))
            .withMessage("Material code cannot be null");
    }

    @Test
    @DisplayName("Should throw exception when code is empty")
    void shouldThrowExceptionWhenEmpty() {
        assertThatIllegalArgumentException()
            .isThrownBy(() -> MaterialCode.of("   "))
            .withMessage("Material code cannot be empty");
    }

    @Test
    @DisplayName("Should support equality comparison")
    void shouldSupportEqualityComparison() {
        var code1 = MaterialCode.of("mat001");
        var code2 = MaterialCode.of("mat001");
        var code3 = MaterialCode.of("mat002");

        assertThat(code1)
            .isEqualTo(code2)
            .isNotEqualTo(code3);
    }

    @Test
    @DisplayName("Should trim whitespace from code")
    void shouldTrimWhitespace() {
        var code = MaterialCode.of("  MAT001  ");
        assertThat(code.value()).isEqualTo("MAT001");
    }

    @Test
    @DisplayName("Should return string representation equal to value")
    void shouldReturnStringRepresentation() {
        var code = MaterialCode.of("MAT001");
        assertThat(code.toString()).isEqualTo("MAT001");
    }
}
