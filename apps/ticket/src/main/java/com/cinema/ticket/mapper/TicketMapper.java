package com.cinema.ticket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cinema.ticket.entity.po.TicketDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TicketMapper extends BaseMapper<TicketDO> {}
