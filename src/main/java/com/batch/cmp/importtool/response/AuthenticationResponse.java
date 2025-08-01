package com.iqvia.cmp.importtool.response;

public record AuthenticationResponse(
        String ticket,
        long expiryTime
){}
