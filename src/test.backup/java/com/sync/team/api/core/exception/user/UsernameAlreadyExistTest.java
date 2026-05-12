package com.sync.team.api.core.exception.user;

import com.sync.team.api.core.exception.DomainException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class UsernameAlreadyExistTest {

    @Test
    public void usernameAlreadyExistOnSuccess() {
        String username = "johndoe";
        UsernameAlreadyExist exception = new UsernameAlreadyExist(username);

        Assertions.assertEquals("USERNAME_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Username johndoe is already used, please use different username", exception.getMessage());
    }

    @Test
    public void usernameAlreadyExistWithDifferentUsernames() {
        String username1 = "testuser";
        String username2 = "anotheruser";

        UsernameAlreadyExist exception1 = new UsernameAlreadyExist(username1);
        UsernameAlreadyExist exception2 = new UsernameAlreadyExist(username2);

        Assertions.assertEquals("USERNAME_ALREADY_EXIST", exception1.getCode());
        Assertions.assertEquals("USERNAME_ALREADY_EXIST", exception2.getCode());
        Assertions.assertEquals("Username testuser is already used, please use different username", exception1.getMessage());
        Assertions.assertEquals("Username anotheruser is already used, please use different username", exception2.getMessage());
    }

    @Test
    public void usernameAlreadyExistWithComplexUsername() {
        String complexUsername = "user_name-123";
        UsernameAlreadyExist exception = new UsernameAlreadyExist(complexUsername);

        Assertions.assertEquals("USERNAME_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Username user_name-123 is already used, please use different username", exception.getMessage());
    }

    @Test
    public void usernameAlreadyExistWithLongUsername() {
        String longUsername = "averylongusernamethatmightbeused";
        UsernameAlreadyExist exception = new UsernameAlreadyExist(longUsername);

        Assertions.assertEquals("USERNAME_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Username averylongusernamethatmightbeused is already used, please use different username", exception.getMessage());
    }

    @Test
    public void usernameAlreadyExistWithShortUsername() {
        String shortUsername = "abc";
        UsernameAlreadyExist exception = new UsernameAlreadyExist(shortUsername);

        Assertions.assertEquals("USERNAME_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Username abc is already used, please use different username", exception.getMessage());
    }

    @Test
    public void usernameAlreadyExistWithNumericUsername() {
        String numericUsername = "user123";
        UsernameAlreadyExist exception = new UsernameAlreadyExist(numericUsername);

        Assertions.assertEquals("USERNAME_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Username user123 is already used, please use different username", exception.getMessage());
    }

    @Test
    public void usernameAlreadyExistWithUppercaseUsername() {
        String uppercaseUsername = "USERNAME";
        UsernameAlreadyExist exception = new UsernameAlreadyExist(uppercaseUsername);

        Assertions.assertEquals("USERNAME_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Username USERNAME is already used, please use different username", exception.getMessage());
    }

    @Test
    public void usernameAlreadyExistWithMixedCaseUsername() {
        String mixedCaseUsername = "UserName123";
        UsernameAlreadyExist exception = new UsernameAlreadyExist(mixedCaseUsername);

        Assertions.assertEquals("USERNAME_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Username UserName123 is already used, please use different username", exception.getMessage());
    }

    @Test
    public void usernameAlreadyExistWithNullUsername() {
        UsernameAlreadyExist exception = new UsernameAlreadyExist(null);

        Assertions.assertEquals("USERNAME_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Username null is already used, please use different username", exception.getMessage());
    }

    @Test
    public void usernameAlreadyExistWithEmptyUsername() {
        UsernameAlreadyExist exception = new UsernameAlreadyExist("");

        Assertions.assertEquals("USERNAME_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Username  is already used, please use different username", exception.getMessage());
    }

    @Test
    public void usernameAlreadyExistExtendsDomainException() {
        String username = "testuser";
        UsernameAlreadyExist exception = new UsernameAlreadyExist(username);

        Assertions.assertTrue(exception instanceof DomainException);
        Assertions.assertTrue(exception instanceof RuntimeException);
        Assertions.assertTrue(exception instanceof Exception);
    }

    @Test
    public void usernameAlreadyExistCodeIsConstant() {
        String username1 = "user1";
        String username2 = "user2";
        
        UsernameAlreadyExist exception1 = new UsernameAlreadyExist(username1);
        UsernameAlreadyExist exception2 = new UsernameAlreadyExist(username2);

        Assertions.assertEquals(exception1.getCode(), exception2.getCode());
        Assertions.assertEquals("USERNAME_ALREADY_EXIST", exception1.getCode());
    }

    @Test
    public void usernameAlreadyExistMessageFormat() {
        String username = "formattest";
        UsernameAlreadyExist exception = new UsernameAlreadyExist(username);

        String expectedMessage = "Username formattest is already used, please use different username";
        Assertions.assertEquals(expectedMessage, exception.getMessage());
        Assertions.assertTrue(exception.getMessage().contains(username));
        Assertions.assertTrue(exception.getMessage().startsWith("Username"));
        Assertions.assertTrue(exception.getMessage().endsWith("please use different username"));
    }

    @Test
    public void usernameAlreadyExistWithSpecialCharacters() {
        String specialUsername = "user@#$";
        UsernameAlreadyExist exception = new UsernameAlreadyExist(specialUsername);

        Assertions.assertEquals("USERNAME_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Username user@#$ is already used, please use different username", exception.getMessage());
    }

    @Test
    public void usernameAlreadyExistMessageContainsUsername() {
        String[] testUsernames = {"test1", "test2", "test3", "differentuser"};
        
        for (String username : testUsernames) {
            UsernameAlreadyExist exception = new UsernameAlreadyExist(username);
            Assertions.assertTrue(exception.getMessage().contains(username));
        }
    }
}