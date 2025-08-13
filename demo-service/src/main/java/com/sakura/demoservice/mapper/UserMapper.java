package com.sakura.demoservice.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sakura.democommon.domain.entity.User;
import org.apache.ibatis.annotations.Select;
import org.springframework.data.repository.query.Param;

public interface UserMapper extends BaseMapper<User> {
    /**
     * 根据用户名查询用户
     */
    // MP 支持在 Service 中用 LambdaQueryWrapper 实现，也可写注解
    // 这里你可以选择不写，直接在 Service 用 wrapper 查询
    // 如果需要注解方式：

    @Select("SELECT id, username, password, nick_name, status, email, phonenumber, " +
            "sex, avatar, create_by, create_time, update_by, update_time, del_flag, remark " +
            "FROM sys_user " +
            "WHERE username = #{username} AND del_flag = '0'")
    User selectByUsername(@Param("username") String username);



}
