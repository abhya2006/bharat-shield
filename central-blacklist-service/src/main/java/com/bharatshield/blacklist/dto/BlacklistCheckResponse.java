package com.bharatshield.blacklist.dto;

import com.bharatshield.blacklist.entity.BlacklistEntry;

public record BlacklistCheckResponse(
        String app,
        String userId,
        boolean blacklisted,
        BlacklistEntry entry
) {}
