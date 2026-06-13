package com.md.baseplatform.mapper;

import com.md.baseplatform.entity.Drone;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 无人机 MyBatis 数据访问接口。
 */
public interface DroneMapper {
    int insert(Drone drone);
    int update(Drone drone);
    int deleteById(@Param("id") Long id);
    Drone selectById(@Param("id") Long id);
    /** 按关键字模糊匹配编号、型号、用途 */
    List<Drone> selectByKeyword(@Param("keyword") String keyword);
}
