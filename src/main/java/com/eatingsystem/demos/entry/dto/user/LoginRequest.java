package com.eatingsystem.demos.entry.dto.user;

import lombok.Data;

@Data
public class LoginRequest {
    private String userAccount;
    private String password;

}
