package net.dmy.common.annotation;

import java.lang.annotation.*;

/**
 * 权限注解，用于标记需要特定权限才能访问的接口
 * 
 * @author dmy
 * @date 2025-06-18
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermissions {

    /**
     * 所需权限，可以是多个
     */
    String[] value() default {};

    /**
     * 权限逻辑类型
     */
    Logical logical() default Logical.AND;

    /**
     * 逻辑类型枚举
     */
    enum Logical {
        /**
         * 必须满足所有权限
         */
        AND,
        
        /**
         * 满足任一权限即可
         */
        OR
    }
}