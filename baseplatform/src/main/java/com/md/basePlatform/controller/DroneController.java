package com.md.baseplatform.controller;

import com.md.baseplatform.common.ApiResponse;
import com.md.baseplatform.dto.DroneCreateRequest;
import com.md.baseplatform.entity.Drone;
import com.md.baseplatform.service.DroneService;
import java.util.List;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 无人机管理 REST 接口。
 */
@RestController
@RequestMapping("/api/drones")
public class DroneController {
    private final DroneService droneService;

    public DroneController(DroneService droneService) {
        this.droneService = droneService;
    }

    /** 新增无人机 */
    @PostMapping
    public ApiResponse<Long> create(@Valid @RequestBody DroneCreateRequest request) {
        return ApiResponse.ok(droneService.create(request));
    }

    /** 编辑无人机 */
    @PutMapping("/{id}")
    public ApiResponse<Long> update(@PathVariable("id") Long id, @Valid @RequestBody DroneCreateRequest request) {
        return ApiResponse.ok(droneService.update(id, request));
    }

    /** 删除无人机 */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Long id) {
        droneService.delete(id);
        return ApiResponse.ok(null);
    }

    /** 按 ID 查无人机详情 */
    @GetMapping("/{id}")
    public ApiResponse<Drone> getById(@PathVariable("id") Long id) {
        return ApiResponse.ok(droneService.getById(id));
    }

    /** 关键字模糊查询 */
    @GetMapping
    public ApiResponse<List<Drone>> search(@RequestParam(value = "keyword", required = false) String keyword) {
        return ApiResponse.ok(droneService.search(keyword));
    }
}
