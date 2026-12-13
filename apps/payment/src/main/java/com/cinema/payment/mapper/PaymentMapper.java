package com.cinema.payment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cinema.payment.entity.po.PaymentDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PaymentMapper extends BaseMapper<PaymentDO> {}
