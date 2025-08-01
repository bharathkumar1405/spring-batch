package com.iqvia.cmp.importtool.request;

import lombok.Builder;

@Builder
public record AuthenticationRequest (
     String connectorName,
     String url,
     String username,
     String password){}
