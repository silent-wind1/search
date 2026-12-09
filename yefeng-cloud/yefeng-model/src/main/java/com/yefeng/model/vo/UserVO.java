package com.yefeng.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class UserVO {
    private Long id ;
    private String userName ;
    private String address ;
    private List<OrderVO> orders;
}
