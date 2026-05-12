package com.sync.team.api.application.outbound.otp;

import com.sync.team.api.core.domain.otp.Otp;
import com.sync.team.api.core.domain.otp.OtpCode;
import com.sync.team.api.core.domain.otp.OtpType;
import com.sync.team.api.core.domain.user.Email;
import com.sync.team.api.core.domain.user.SyncTeamId;

import java.util.Optional;

public interface OtpRepository {
    void save(Otp otp);
    Optional<Otp> findByUserIdAndType(SyncTeamId userId, OtpType type);
    Optional<Otp> findByEmailAndCodeAndType(Email email, OtpCode code, OtpType type);
    void markAsUsed(SyncTeamId userId, OtpType type);
    void deleteByUserIdAndType(SyncTeamId userId, OtpType type);
}