package net.dmy.courseserver.model.enums;

import lombok.Getter;

/**
 * 资源类型枚举
 * 
 * @author dmy
 */
@Getter
public enum ResourceTypeEnum {
    
    /**
     * 视频
     */
    VIDEO(1, "视频"),
    
    /**
     * 文档
     */
    DOCUMENT(2, "文档"),
    
    /**
     * 图片
     */
    IMAGE(3, "图片"),
    
    /**
     * 其他
     */
    OTHER(4, "其他");
    
    private final Integer code;
    private final String desc;
    
    ResourceTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    /**
     * 根据编码获取枚举
     */
    public static ResourceTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ResourceTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
} 