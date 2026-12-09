package com.yefeng.feign.api;

import com.yefeng.model.vo.OrderVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(
        value="yefeng-order",
        contextId = "OrderFeignClient"
)
public interface OrderFeignClient {
    @GetMapping(value = "/api/order/queryOrderByOrderId/{userId}")
    List<OrderVO> queryOrderByOrderId(@PathVariable Long userId);
}
