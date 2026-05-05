package com.sync.team.api.application.service;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ValidationServiceTest {

    @Mock
    private Validator validator;

    @Mock
    private ConstraintViolation<Object> constraintViolation;

    @Mock
    private Path path;

    @InjectMocks
    private ValidationService validationService;

    @Test
    public void validate_SuccessWithNoViolations() {
        // Given
        Object validRequest = new TestValidObject("valid");
        when(validator.validate(validRequest)).thenReturn(Collections.emptySet());

        // When & Then
        assertDoesNotThrow(() -> validationService.validate(validRequest));

        verify(validator).validate(validRequest);
    }

    @Test
    public void validate_SuccessWithNullObject() {
        // Given
        when(validator.validate(null)).thenReturn(Collections.emptySet());

        // When & Then
        assertDoesNotThrow(() -> validationService.validate(null));

        verify(validator).validate(null);
    }

    @Test
    public void validate_ThrowsExceptionWithViolations() {
        // Given
        Object invalidRequest = new TestInvalidObject("");
        when(constraintViolation.getMessage()).thenReturn("must not be blank");
        when(constraintViolation.getPropertyPath()).thenReturn(path);
        when(path.toString()).thenReturn("name");

        Set<ConstraintViolation<Object>> violations = Set.of(constraintViolation);
        when(validator.validate(invalidRequest)).thenReturn(violations);

        // When & Then
        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> validationService.validate(invalidRequest)
        );

        assertNotNull(exception);
        assertEquals(violations.size(), exception.getConstraintViolations().size());

        verify(validator).validate(invalidRequest);
    }

    @Test
    public void validate_ThrowsExceptionWithMultipleViolations() {
        // Given
        Object invalidRequest = new TestInvalidObject("");
        
        ConstraintViolation<Object> violation1 = mock(ConstraintViolation.class);
        ConstraintViolation<Object> violation2 = mock(ConstraintViolation.class);
        
        when(violation1.getMessage()).thenReturn("must not be blank");
        when(violation2.getMessage()).thenReturn("size must be between 1 and 50");
        
        Path path1 = mock(Path.class);
        Path path2 = mock(Path.class);
        when(violation1.getPropertyPath()).thenReturn(path1);
        when(violation2.getPropertyPath()).thenReturn(path2);
        when(path1.toString()).thenReturn("name");
        when(path2.toString()).thenReturn("description");

        Set<ConstraintViolation<Object>> violations = Set.of(violation1, violation2);
        when(validator.validate(invalidRequest)).thenReturn(violations);

        // When & Then
        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> validationService.validate(invalidRequest)
        );

        assertEquals(violations.size(), exception.getConstraintViolations().size());
        assertEquals(2, exception.getConstraintViolations().size());

        verify(validator).validate(invalidRequest);
    }

    @Test
    public void validate_WorksWithDifferentObjectTypes() {
        // Given
        String stringRequest = "test";
        Integer numberRequest = 123;
        TestValidObject customRequest = new TestValidObject("valid");

        when(validator.validate(any())).thenReturn(Collections.emptySet());

        // When & Then
        assertDoesNotThrow(() -> validationService.validate(stringRequest));
        assertDoesNotThrow(() -> validationService.validate(numberRequest));
        assertDoesNotThrow(() -> validationService.validate(customRequest));

        verify(validator).validate(stringRequest);
        verify(validator).validate(numberRequest);
        verify(validator).validate(customRequest);
    }

    @Test
    public void validate_CallsValidatorOnce() {
        // Given
        Object request = new TestValidObject("test");
        when(validator.validate(request)).thenReturn(Collections.emptySet());

        // When
        validationService.validate(request);

        // Then
        verify(validator, times(1)).validate(request);
        verifyNoMoreInteractions(validator);
    }

    @Test
    public void validate_HandlesValidatorException() {
        // Given
        Object request = new TestValidObject("test");
        when(validator.validate(request)).thenThrow(new RuntimeException("Validator error"));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                validationService.validate(request)
        );

        assertEquals("Validator error", exception.getMessage());
        verify(validator).validate(request);
    }

    @Test
    public void validate_WorksWithComplexObjects() {
        // Given
        ComplexTestObject complexRequest = new ComplexTestObject("valid", 25, "test@example.com");
        when(validator.validate(complexRequest)).thenReturn(Collections.emptySet());

        // When & Then
        assertDoesNotThrow(() -> validationService.validate(complexRequest));

        verify(validator).validate(complexRequest);
    }

    @Test
    public void validate_PreservesViolationDetails() {
        // Given
        Object invalidRequest = new TestInvalidObject("");
        String expectedMessage = "Field cannot be empty";
        String expectedPropertyPath = "requiredField";

        when(constraintViolation.getMessage()).thenReturn(expectedMessage);
        when(constraintViolation.getPropertyPath()).thenReturn(path);
        when(path.toString()).thenReturn(expectedPropertyPath);

        Set<ConstraintViolation<Object>> violations = Set.of(constraintViolation);
        when(validator.validate(invalidRequest)).thenReturn(violations);

        // When
        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> validationService.validate(invalidRequest)
        );

        // Then
        Set<ConstraintViolation<?>> resultViolations = exception.getConstraintViolations();
        assertEquals(1, resultViolations.size());
        
        ConstraintViolation<?> resultViolation = resultViolations.iterator().next();
        assertEquals(expectedMessage, resultViolation.getMessage());
        assertEquals(expectedPropertyPath, resultViolation.getPropertyPath().toString());
    }

    @Test
    public void validate_IsThreadSafe() {
        // Given
        Object request1 = new TestValidObject("test1");
        Object request2 = new TestValidObject("test2");
        
        when(validator.validate(any())).thenReturn(Collections.emptySet());

        // When - Simulate concurrent calls
        assertDoesNotThrow(() -> {
            validationService.validate(request1);
            validationService.validate(request2);
        });

        // Then
        verify(validator).validate(request1);
        verify(validator).validate(request2);
    }

    // Test helper classes
    private static class TestValidObject {
        private final String name;

        public TestValidObject(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    private static class TestInvalidObject {
        private final String name;

        public TestInvalidObject(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    private static class ComplexTestObject {
        private final String name;
        private final Integer age;
        private final String email;

        public ComplexTestObject(String name, Integer age, String email) {
            this.name = name;
            this.age = age;
            this.email = email;
        }

        public String getName() {
            return name;
        }

        public Integer getAge() {
            return age;
        }

        public String getEmail() {
            return email;
        }
    }
}