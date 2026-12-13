package com.cinema.notification.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cinema.notification.entity.po.NotificationDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NotificationMapper extends BaseMapper<NotificationDO> {}
