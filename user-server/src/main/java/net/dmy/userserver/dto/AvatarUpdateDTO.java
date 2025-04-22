package net.dmy.userserver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author dmy
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvatarUpdateDTO {
    private String url;
    private Long fileId;
}