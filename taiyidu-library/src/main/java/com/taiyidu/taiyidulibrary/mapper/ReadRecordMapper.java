package com.taiyidu.taiyidulibrary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taiyidu.taiyidulibrary.domain.po.UserReadRecord;
import io.lettuce.core.dynamic.annotation.Param;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Mapper
public interface ReadRecordMapper extends BaseMapper<UserReadRecord> {
    /**
     * 批量插入或更新
     *
     * @param list 数据列表
     * @return 影响行数
     */
    int batchInsertOrUpdate(@Param("list") List<UserReadRecord> list);
}
