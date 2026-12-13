package com.cinema.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cinema.movie.entity.po.OutboxDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OutboxMapper extends BaseMapper<OutboxDO> {
    @Select("SELECT * FROM movie_outbox WHERE status = 'PENDING' LIMIT #{limit}")
    List<OutboxDO> findPending(int limit);
}
