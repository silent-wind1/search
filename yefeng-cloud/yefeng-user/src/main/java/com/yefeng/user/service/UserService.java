package com.yefeng.user.service;

import com.yefeng.model.entity.Order;
import com.yefeng.model.entity.User;
import com.yefeng.model.vo.UserVO;

public interface UserService {

    // 根据用户的id查询用户详情
    User findUserByUserId(Long userId) ;

    UserVO findCartByUserId(Long userId);

    void sendPayOrder();
}