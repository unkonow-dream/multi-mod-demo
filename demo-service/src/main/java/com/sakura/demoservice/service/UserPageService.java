package com.sakura.demoservice.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sakura.democommon.domain.entity.User;

public interface UserPageService {
    Page<User> getUserPage(int pageNum, int pageSize, String name);

}
