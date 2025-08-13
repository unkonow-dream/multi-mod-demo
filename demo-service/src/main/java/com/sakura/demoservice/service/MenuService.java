package com.sakura.demoservice.service;

import com.sakura.democommon.domain.entity.Menu;

import java.util.List;

public interface MenuService {
    List<Menu> getMenusByCurrentUser();
}
