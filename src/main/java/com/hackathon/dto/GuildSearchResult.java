package com.hackathon.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GuildSearchResult {

    private final Long id;
    private final String name;
    private final String description;
    private final String ownerLoginId;
    private final boolean joined;
}
