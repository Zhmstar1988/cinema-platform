package com.cinema.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cinema.auth.entity.po.SysUserDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUserDO> {
    SysUserDO selectByUsername(String username);
}
