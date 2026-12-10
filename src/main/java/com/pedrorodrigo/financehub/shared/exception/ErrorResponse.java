package com.pedrorodrigo.financehub.shared.exception;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(

        int status,
        String error,
        List<String> message,
        String path,
        Instant timestamp

) {}
