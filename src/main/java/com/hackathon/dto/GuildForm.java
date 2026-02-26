package com.hackathon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class GuildForm {

    @NotBlank(message = "ギルド名を入力してください")
    @Size(max = 100)
    private String name;

    @Size(max = 500)
    private String description;
}
