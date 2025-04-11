package net.dmy.common.annotation;

import java.lang.annotation.*;

/**
 * 角色注解，用于标记需要特定角色才能访问的接口
 * 
 * @author dmy
 * @date 2025-06-18
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresRoles {

    /**
     * 所需角色，可以是多个 
     * 角色包括：ADMIN, TEACHER, STUDENT, GUEST
     */
    String[] value() default {};

    /**
     * 角色逻辑类型
     */
    Logical logical() default Logical.AND;

    /**
     * 逻辑类型枚举
     */
    enum Logical {
        /**
         * 必须满足所有角色
         */
        AND,
        
        /**
         * 满足任一角色即可
         */
        OR
    }
}