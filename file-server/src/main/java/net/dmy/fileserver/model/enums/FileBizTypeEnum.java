package net.dmy.fileserver.model.enums;

/**
 * 文件业务类型枚举
 */
public enum FileBizTypeEnum {
    /**
     * 课程封面
     */
    COURSE_COVER("course_cover", "课程封面"),
    
    /**
     * 课程视频
     */
    COURSE_VIDEO("course_video", "课程视频"),
    
    /**
     * 用户头像
     */
    USER_AVATAR("user_avatar", "用户头像"),
    
    /**
     * 教学资料
     */
    TEACHING_MATERIAL("teaching_material", "教学资料"),
    
    /**
     * 通用文件
     */
    COMMON("common", "通用文件");
    
    private final String code;
    private final String desc;
    
    FileBizTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDesc() {
        return desc;
    }
    
    /**
     * 根据编码获取枚举
     */
    public static FileBizTypeEnum getByCode(String code) {
        for (FileBizTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return COMMON;
    }
} 