package com.md.baseplatform.service;

import com.md.baseplatform.dto.DroneCreateRequest;
import com.md.baseplatform.entity.Drone;
import java.util.List;

/**
 * 无人机业务服务接口。
 */
public interface DroneService {
    /** 新增无人机，返回 ID */
    Long create(DroneCreateRequest request);

    /** 更新无人机，返回 ID */
    Long update(Long id, DroneCreateRequest request);

    /** 删除无人机 */
    void delete(Long id);

    /** 按 ID 查询，不存在则抛异常 */
    Drone getById(Long id);

    /** 按关键字模糊查询 */
    List<Drone> search(String keyword);
}
