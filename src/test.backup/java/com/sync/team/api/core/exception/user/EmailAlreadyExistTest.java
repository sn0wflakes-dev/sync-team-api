package com.sync.team.api.core.exception.user;

import com.sync.team.api.core.exception.DomainException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class EmailAlreadyExistTest {

    @Test
    public void emailAlreadyExistOnSuccess() {
        String email = "john.doe@example.com";
        EmailAlreadyExist exception = new EmailAlreadyExist(email);

        Assertions.assertEquals("EMAIL_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Email john.doe@example.com is already used, please use different email", exception.getMessage());
    }

    @Test
    public void emailAlreadyExistWithDifferentEmails() {
        String email1 = "test@example.com";
        String email2 = "another@example.org";

        EmailAlreadyExist exception1 = new EmailAlreadyExist(email1);
        EmailAlreadyExist exception2 = new EmailAlreadyExist(email2);

        Assertions.assertEquals("EMAIL_ALREADY_EXIST", exception1.getCode());
        Assertions.assertEquals("EMAIL_ALREADY_EXIST", exception2.getCode());
        Assertions.assertEquals("Email test@example.com is already used, please use different email", exception1.getMessage());
        Assertions.assertEquals("Email another@example.org is already used, please use different email", exception2.getMessage());
    }

    @Test
    public void emailAlreadyExistWithComplexEmail() {
        String complexEmail = "user.name+tag@subdomain.example.com";
        EmailAlreadyExist exception = new EmailAlreadyExist(complexEmail);

        Assertions.assertEquals("EMAIL_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Email user.name+tag@subdomain.example.com is already used, please use different email", exception.getMessage());
    }

    @Test
    public void emailAlreadyExistWithLongEmail() {
        String longEmail = "verylongemailaddress.with.many.dots@verylongdomainname.example.com";
        EmailAlreadyExist exception = new EmailAlreadyExist(longEmail);

        Assertions.assertEquals("EMAIL_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Email verylongemailaddress.with.many.dots@verylongdomainname.example.com is already used, please use different email", exception.getMessage());
    }

    @Test
    public void emailAlreadyExistWithShortEmail() {
        String shortEmail = "a@b.co";
        EmailAlreadyExist exception = new EmailAlreadyExist(shortEmail);

        Assertions.assertEquals("EMAIL_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Email a@b.co is already used, please use different email", exception.getMessage());
    }

    @Test
    public void emailAlreadyExistWithNumericEmail() {
        String numericEmail = "user123@domain456.com";
        EmailAlreadyExist exception = new EmailAlreadyExist(numericEmail);

        Assertions.assertEquals("EMAIL_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Email user123@domain456.com is already used, please use different email", exception.getMessage());
    }

    @Test
    public void emailAlreadyExistWithUppercaseEmail() {
        String uppercaseEmail = "USER@EXAMPLE.COM";
        EmailAlreadyExist exception = new EmailAlreadyExist(uppercaseEmail);

        Assertions.assertEquals("EMAIL_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Email USER@EXAMPLE.COM is already used, please use different email", exception.getMessage());
    }

    @Test
    public void emailAlreadyExistWithMixedCaseEmail() {
        String mixedCaseEmail = "User.Name@Example.Com";
        EmailAlreadyExist exception = new EmailAlreadyExist(mixedCaseEmail);

        Assertions.assertEquals("EMAIL_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Email User.Name@Example.Com is already used, please use different email", exception.getMessage());
    }

    @Test
    public void emailAlreadyExistWithHyphensInDomain() {
        String emailWithHyphens = "user@my-domain-name.com";
        EmailAlreadyExist exception = new EmailAlreadyExist(emailWithHyphens);

        Assertions.assertEquals("EMAIL_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Email user@my-domain-name.com is already used, please use different email", exception.getMessage());
    }

    @Test
    public void emailAlreadyExistWithUnderscoresInUsername() {
        String emailWithUnderscores = "user_name@example.com";
        EmailAlreadyExist exception = new EmailAlreadyExist(emailWithUnderscores);

        Assertions.assertEquals("EMAIL_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Email user_name@example.com is already used, please use different email", exception.getMessage());
    }

    @Test
    public void emailAlreadyExistWithNullEmail() {
        EmailAlreadyExist exception = new EmailAlreadyExist(null);

        Assertions.assertEquals("EMAIL_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Email null is already used, please use different email", exception.getMessage());
    }

    @Test
    public void emailAlreadyExistWithEmptyEmail() {
        EmailAlreadyExist exception = new EmailAlreadyExist("");

        Assertions.assertEquals("EMAIL_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Email  is already used, please use different email", exception.getMessage());
    }

    @Test
    public void emailAlreadyExistExtendsDomainException() {
        String email = "test@example.com";
        EmailAlreadyExist exception = new EmailAlreadyExist(email);

        Assertions.assertTrue(exception instanceof DomainException);
        Assertions.assertTrue(exception instanceof RuntimeException);
        Assertions.assertTrue(exception instanceof Exception);
    }

    @Test
    public void emailAlreadyExistCodeIsConstant() {
        String email1 = "user1@example.com";
        String email2 = "user2@example.com";
        
        EmailAlreadyExist exception1 = new EmailAlreadyExist(email1);
        EmailAlreadyExist exception2 = new EmailAlreadyExist(email2);

        Assertions.assertEquals(exception1.getCode(), exception2.getCode());
        Assertions.assertEquals("EMAIL_ALREADY_EXIST", exception1.getCode());
    }

    @Test
    public void emailAlreadyExistMessageFormat() {
        String email = "format.test@example.com";
        EmailAlreadyExist exception = new EmailAlreadyExist(email);

        String expectedMessage = "Email format.test@example.com is already used, please use different email";
        Assertions.assertEquals(expectedMessage, exception.getMessage());
        Assertions.assertTrue(exception.getMessage().contains(email));
        Assertions.assertTrue(exception.getMessage().startsWith("Email"));
        Assertions.assertTrue(exception.getMessage().endsWith("please use different email"));
    }

    @Test
    public void emailAlreadyExistWithSpecialCharactersInUsername() {
        String specialEmail = "user%name@example.com";
        EmailAlreadyExist exception = new EmailAlreadyExist(specialEmail);

        Assertions.assertEquals("EMAIL_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Email user%name@example.com is already used, please use different email", exception.getMessage());
    }

    @Test
    public void emailAlreadyExistWithLongTLD() {
        String emailWithLongTLD = "user@example.museum";
        EmailAlreadyExist exception = new EmailAlreadyExist(emailWithLongTLD);

        Assertions.assertEquals("EMAIL_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Email user@example.museum is already used, please use different email", exception.getMessage());
    }

    @Test
    public void emailAlreadyExistWithSubdomains() {
        String emailWithSubdomains = "user@mail.subdomain.example.com";
        EmailAlreadyExist exception = new EmailAlreadyExist(emailWithSubdomains);

        Assertions.assertEquals("EMAIL_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Email user@mail.subdomain.example.com is already used, please use different email", exception.getMessage());
    }

    @Test
    public void emailAlreadyExistMessageContainsEmail() {
        String[] testEmails = {"test1@example.com", "test2@example.org", "test3@example.net", "different@domain.com"};
        
        for (String email : testEmails) {
            EmailAlreadyExist exception = new EmailAlreadyExist(email);
            Assertions.assertTrue(exception.getMessage().contains(email));
        }
    }

    @Test
    public void emailAlreadyExistWithInternationalDomain() {
        String internationalEmail = "user@münchen.de";
        EmailAlreadyExist exception = new EmailAlreadyExist(internationalEmail);

        Assertions.assertEquals("EMAIL_ALREADY_EXIST", exception.getCode());
        Assertions.assertEquals("Email user@münchen.de is already used, please use different email", exception.getMessage());
    }
}