package com.yefeng.user.service.impl;

import com.yefeng.feign.api.OrderFeignClient;
import com.yefeng.model.entity.User;
import com.yefeng.model.vo.OrderVO;
import com.yefeng.model.vo.UserVO;
import com.yefeng.user.mapper.UserMapper;
import com.yefeng.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OrderFeignClient orderFeignClient;

    @Autowired
    private RabbitTemplate rabbitTemplate;


    @Override
    public User findUserByUserId(Long userId) {
        return userMapper.findUserByUserId(userId);
    }

    @Override
    public UserVO findCartByUserId(Long userId) {
        User userInfo = userMapper.findUserByUserId(userId);
        if (userInfo == null) {
            log.warn("用户不存在");
            return null;
        }
        List<OrderVO> orderVO = orderFeignClient.queryOrderByOrderId(userInfo.getId());
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(userInfo, userVO);
        userVO.setOrders(orderVO);
        return userVO;
    }

    @Override
    public void sendPayOrder() {
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String messages = "这是一条延时消息，消息的发送时间为：" + LocalTime.now().format(timeFormatter);
        rabbitTemplate.convertAndSend(
                "demo.delay.direct",
                "demo.delay",
                messages,
                message -> {
                    // 消息在缓冲队列中存留5秒，过期后由 RabbitMQ 自动转入死信队列。
                    message.getMessageProperties().setExpiration("5000");
                    return message;
                });
        log.info("已向缓冲队列 demo.delay.queue 发送消息，过期时间为5秒");
    }
}
