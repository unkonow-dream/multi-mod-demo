package com.sakura.demoservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sakura.democommon.domain.entity.Menu;
import org.apache.ibatis.annotations.Select;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface MenuMapper extends BaseMapper<Menu> {

    @Select("""
            SELECT DISTINCT m.id, m.menu_name, m.path, m.component, m.parent_id,
                            m.order_num, m.icon, m.menu_type, m.perms, m.visible
            FROM sys_menu m
            INNER JOIN sys_role_menu rm ON m.id = rm.menu_id
            INNER JOIN sys_user_role ur ON rm.role_id = ur.role_id
            WHERE ur.user_id = #{userId}
              AND m.status = '0'
              AND m.del_flag = '0'
              AND m.visible = '0'
              AND m.menu_type IN ('M', 'C')  -- 目录(M) 和 菜单(C)，排除按钮(F)
            ORDER BY m.parent_id, m.order_num
            """)
    List<Menu> selectMenusByUserId(Long userId);
    /**
     * 根据用户ID查询其拥有的权限标识（permissions）
     * 用于 Spring Security 的 hasAuthority() 判断
     */
    @Select("""
        SELECT DISTINCT m.perms
        FROM sys_menu m
        INNER JOIN sys_role_menu rm ON m.id = rm.menu_id
        INNER JOIN sys_user_role ur ON rm.role_id = ur.role_id
        WHERE ur.user_id = #{userId}
          AND m.status = '0'
          AND m.del_flag = '0'
          AND m.perms IS NOT NULL
          AND m.perms != ''
        """)
    List<String> selectPermsByUserId(Long userId);
}
