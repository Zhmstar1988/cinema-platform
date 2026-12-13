package com.cinema.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cinema.order.entity.do.OrderDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<OrderDO> { }
