package com.samjongteamproject02.backend.dto.auth.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TokenResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType;    // e.g. "Bearer"
    private long   expiresIn;    // accessToken 만료(ms)
}
