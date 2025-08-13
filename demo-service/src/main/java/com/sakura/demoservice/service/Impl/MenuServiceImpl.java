package com.sakura.demoservice.service.Impl;

import com.sakura.democommon.domain.entity.Menu;
import com.sakura.democore.utils.SecurityUtils;
import com.sakura.demoservice.mapper.MenuMapper;
import com.sakura.demoservice.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MenuServiceImpl implements MenuService {

    @Autowired
    private MenuMapper menuMapper;

//    @Autowired
//    private MenuBuildService menuBuildService; // 可选：提取构建树逻辑

    @Override
    public List<Menu> getMenusByCurrentUser() {
        Long userId = SecurityUtils.getUserId();
        List<Menu> menus = menuMapper.selectMenusByUserId(userId);
        return buildTree(menus);
    }

    private List<Menu> buildTree(List<Menu> menus) {
        // 构建父子关系，返回根节点
        Map<Long, Menu> map = menus.stream()
                .collect(Collectors.toMap(Menu::getId, Function.identity()));

        List<Menu> tree = new ArrayList<>();
        for (Menu menu : menus) {
            Long parentId = menu.getParentId();
            if (parentId == null || parentId == 0) {
                tree.add(menu);
            } else {
                Menu parent = map.get(parentId);
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(menu);
                }
            }
        }
        tree.sort(Comparator.comparing(Menu::getOrderNum));
        return tree;
    }
}
