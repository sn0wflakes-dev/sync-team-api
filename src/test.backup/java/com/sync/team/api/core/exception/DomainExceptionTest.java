package com.sync.team.api.core.exception;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class DomainExceptionTest {

    private static class TestDomainException extends DomainException {
        public TestDomainException(String code, String message) {
            super(code, message);
        }
    }

    @Test
    public void domainExceptionOnSuccessWithCodeAndMessage() {
        String code = "TEST_ERROR";
        String message = "This is a test error message";
        
        TestDomainException exception = new TestDomainException(code, message);

        Assertions.assertEquals(code, exception.getCode());
        Assertions.assertEquals(message, exception.getMessage());
    }

    @Test
    public void domainExceptionExtendsRuntimeException() {
        String code = "RUNTIME_TEST";
        String message = "Runtime test message";
        
        TestDomainException exception = new TestDomainException(code, message);

        Assertions.assertTrue(exception instanceof RuntimeException);
        Assertions.assertTrue(exception instanceof DomainException);
    }

    @Test
    public void domainExceptionWithNullCode() {
        String message = "Test message with null code";
        
        TestDomainException exception = new TestDomainException(null, message);

        Assertions.assertNull(exception.getCode());
        Assertions.assertEquals(message, exception.getMessage());
    }

    @Test
    public void domainExceptionWithEmptyCode() {
        String code = "";
        String message = "Test message with empty code";
        
        TestDomainException exception = new TestDomainException(code, message);

        Assertions.assertEquals(code, exception.getCode());
        Assertions.assertEquals(message, exception.getMessage());
    }

    @Test
    public void domainExceptionWithNullMessage() {
        String code = "NULL_MESSAGE_TEST";
        
        TestDomainException exception = new TestDomainException(code, null);

        Assertions.assertEquals(code, exception.getCode());
        Assertions.assertNull(exception.getMessage());
    }

    @Test
    public void domainExceptionWithEmptyMessage() {
        String code = "EMPTY_MESSAGE_TEST";
        String message = "";
        
        TestDomainException exception = new TestDomainException(code, message);

        Assertions.assertEquals(code, exception.getCode());
        Assertions.assertEquals(message, exception.getMessage());
    }

    @Test
    public void domainExceptionWithLongCode() {
        String longCode = "VERY_LONG_ERROR_CODE_THAT_MIGHT_BE_USED_IN_SOME_CASES";
        String message = "Test message with long code";
        
        TestDomainException exception = new TestDomainException(longCode, message);

        Assertions.assertEquals(longCode, exception.getCode());
        Assertions.assertEquals(message, exception.getMessage());
    }

    @Test
    public void domainExceptionWithLongMessage() {
        String code = "LONG_MESSAGE_TEST";
        String longMessage = "This is a very long error message that describes in detail what went wrong " +
                "and provides comprehensive information about the error condition that has occurred " +
                "in the system and what the user should do to resolve it";
        
        TestDomainException exception = new TestDomainException(code, longMessage);

        Assertions.assertEquals(code, exception.getCode());
        Assertions.assertEquals(longMessage, exception.getMessage());
    }

    @Test
    public void domainExceptionWithSpecialCharactersInCode() {
        String codeWithSpecialChars = "ERROR_CODE_WITH_NUMBERS_123_AND_SYMBOLS_!@#";
        String message = "Test message";
        
        TestDomainException exception = new TestDomainException(codeWithSpecialChars, message);

        Assertions.assertEquals(codeWithSpecialChars, exception.getCode());
        Assertions.assertEquals(message, exception.getMessage());
    }

    @Test
    public void domainExceptionWithSpecialCharactersInMessage() {
        String code = "SPECIAL_CHARS_MESSAGE_TEST";
        String messageWithSpecialChars = "Error message with special characters: !@#$%^&*()_+-={}[]|;:,.<>?";
        
        TestDomainException exception = new TestDomainException(code, messageWithSpecialChars);

        Assertions.assertEquals(code, exception.getCode());
        Assertions.assertEquals(messageWithSpecialChars, exception.getMessage());
    }

    @Test
    public void domainExceptionWithUnicodeCharacters() {
        String code = "UNICODE_TEST";
        String unicodeMessage = "Error message with unicode: 测试 テスト тест 🚫 ⚠️";
        
        TestDomainException exception = new TestDomainException(code, unicodeMessage);

        Assertions.assertEquals(code, exception.getCode());
        Assertions.assertEquals(unicodeMessage, exception.getMessage());
    }

    @Test
    public void domainExceptionInheritanceChain() {
        String code = "INHERITANCE_TEST";
        String message = "Test inheritance chain";
        
        TestDomainException exception = new TestDomainException(code, message);

        Assertions.assertTrue(exception instanceof Exception);
        Assertions.assertTrue(exception instanceof RuntimeException);
        Assertions.assertTrue(exception instanceof DomainException);
        Assertions.assertTrue(exception instanceof TestDomainException);
    }
}