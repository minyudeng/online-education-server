package net.dmy.userserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.userserver.entity.UserProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户个人资料Mapper接口
 * 
 * @author dmy
 * @date 2025-04-19
 */
@Mapper
public interface UserProfileMapper extends BaseMapper<UserProfile> {
    
    /**
     * 根据用户ID获取用户资料
     * 
     * @param userId 用户ID
     * @return 用户资料
     */
    @Select("SELECT * FROM user_profile WHERE user_id = #{userId}")
    UserProfile selectByUserId(@Param("userId") Long userId);
}