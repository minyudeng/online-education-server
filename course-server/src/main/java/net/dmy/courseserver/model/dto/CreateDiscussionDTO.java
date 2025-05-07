package net.dmy.courseserver.model.dto;

import lombok.Data;

/**
 * @author dmy
 * @date 2025−05−07
 */
@Data
public class CreateDiscussionDTO {

    private Long courseId;

    private Long userId;

    private String title;

    private String content;

}