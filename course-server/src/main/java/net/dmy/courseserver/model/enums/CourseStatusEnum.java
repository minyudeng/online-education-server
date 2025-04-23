package net.dmy.courseserver.model.enums;

import lombok.Getter;

/**
 * 课程状态枚举
 * 
 * @author dmy
 */
@Getter
public enum CourseStatusEnum {
    
    /**
     * 草稿
     */
    DRAFT(0, "草稿"),
    
    /**
     * 已发布
     */
    PUBLISHED(1, "已发布"),
    
    /**
     * 已下架
     */
    OFFLINE(2, "已下架");
    
    private final Integer code;
    private final String desc;
    
    CourseStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    /**
     * 根据编码获取枚举
     */
    public static CourseStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (CourseStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
} 