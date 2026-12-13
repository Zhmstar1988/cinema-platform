package com.cinema.screening.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cinema.screening.entity.po.ScreeningDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ScreeningMapper extends BaseMapper<ScreeningDO> { }
