package com.pragma.powerup.infrastructure.out.jpa.adapter;

import com.pragma.powerup.infrastructure.out.jpa.repository.ICategoryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryJpaAdapterTest {

    @Mock
    private ICategoryRepository categoryRepository;

    @InjectMocks
    private CategoryJpaAdapter categoryJpaAdapter;

    @Test
    @DisplayName("Should return true when category ID exists in repository")
    void existsById_ShouldReturnTrue_WhenCategoryExists() {
        when(categoryRepository.existsById(1L)).thenReturn(true);

        boolean result = categoryJpaAdapter.existsById(1L);

        assertTrue(result);
        verify(categoryRepository).existsById(1L);
    }

    @Test
    @DisplayName("Should return false when category ID does not exist in repository")
    void existsById_ShouldReturnFalse_WhenCategoryDoesNotExist() {
        when(categoryRepository.existsById(1L)).thenReturn(false);

        boolean result = categoryJpaAdapter.existsById(1L);

        assertFalse(result);
        verify(categoryRepository).existsById(1L);
    }

}
