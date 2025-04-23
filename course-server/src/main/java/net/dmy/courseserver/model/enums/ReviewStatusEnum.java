package net.dmy.courseserver.model.enums;

import lombok.Getter;

/**
 * 评价状态枚举
 * 
 * @author dmy
 */
@Getter
public enum ReviewStatusEnum {
    
    /**
     * 待审核
     */
    PENDING(0, "待审核"),
    
    /**
     * 已发布
     */
    PUBLISHED(1, "已发布"),
    
    /**
     * 已隐藏
     */
    HIDDEN(2, "已隐藏");
    
    private final Integer code;
    private final String desc;
    
    ReviewStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    /**
     * 根据编码获取枚举
     */
    public static ReviewStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ReviewStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
} 