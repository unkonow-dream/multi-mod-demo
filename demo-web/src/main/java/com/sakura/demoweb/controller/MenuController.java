package com.sakura.demoweb.controller;

import com.sakura.democore.common.R;
import com.sakura.demoservice.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system/menu")
public class MenuController {

    @Autowired
    private MenuService menuService;

    /**
     * 获取当前用户的菜单树
     */
    @GetMapping("/getRouters")
    public R getRouters() {
        List<?> menus = menuService.getMenusByCurrentUser();
        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("menus", menus);
        return R.ok().data(dataMap);
    }

}
