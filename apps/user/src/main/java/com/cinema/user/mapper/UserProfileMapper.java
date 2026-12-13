package com.cinema.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cinema.user.entity.po.UserProfileDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserProfileMapper extends BaseMapper<UserProfileDO> {}
