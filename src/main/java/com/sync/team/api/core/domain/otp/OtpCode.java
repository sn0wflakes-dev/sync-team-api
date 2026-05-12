package com.sync.team.api.core.domain.otp;

import java.security.SecureRandom;

public class OtpCode {
    private static final int OTP_LENGTH = 6;
    private static final SecureRandom random = new SecureRandom();
    
    private final String value;
    
    private OtpCode(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("OTP code cannot be null or empty");
        }
        
        if (value.length() != OTP_LENGTH) {
            throw new IllegalArgumentException("OTP code must be exactly " + OTP_LENGTH + " digits");
        }
        
        if (!value.matches("\\d+")) {
            throw new IllegalArgumentException("OTP code must contain only digits");
        }
        
        this.value = value;
    }
    
    public static OtpCode generate() {
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < OTP_LENGTH; i++) {
            otp.append(random.nextInt(10));
        }
        return new OtpCode(otp.toString());
    }
    
    public static OtpCode of(String value) {
        return new OtpCode(value);
    }
    
    public String getValue() {
        return value;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        OtpCode otpCode = (OtpCode) obj;
        return value.equals(otpCode.value);
    }
    
    @Override
    public int hashCode() {
        return value.hashCode();
    }
    
    @Override
    public String toString() {
        return value;
    }
}