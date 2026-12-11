package com.agroquantumledger.service;

import com.agroquantumledger.dto.ChangePasswordRequest;
import com.agroquantumledger.dto.RegisterRequest;
import com.agroquantumledger.entity.User;

public interface AuthService {

    User register(RegisterRequest request);

    void changePassword(String userEmail, ChangePasswordRequest request);

    void initiatePasswordReset(String email);

    void resetPassword(String token, String newPassword);
}
