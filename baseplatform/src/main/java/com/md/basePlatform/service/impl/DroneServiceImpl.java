package com.md.baseplatform.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.md.baseplatform.common.BusinessException;
import com.md.baseplatform.dto.AiAttributesEditMode;
import com.md.baseplatform.dto.AiGenerateRequest;
import com.md.baseplatform.dto.DroneCreateRequest;
import com.md.baseplatform.entity.Drone;
import com.md.baseplatform.mapper.DroneMapper;
import com.md.baseplatform.service.AiAttributeService;
import com.md.baseplatform.service.DroneService;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 无人机业务实现，包含 CRUD 和 AI 属性编辑策略。
 */
@Service
public class DroneServiceImpl implements DroneService {

    private static final Set<String> ALLOWED_STATUSES =
        new HashSet<>(Arrays.asList("ACTIVE", "MAINTENANCE", "RETIRED"));

    private final DroneMapper droneMapper;
    private final AiAttributeService aiAttributeService;
    private final ObjectMapper objectMapper;

    public DroneServiceImpl(DroneMapper droneMapper, AiAttributeService aiAttributeService,
        ObjectMapper objectMapper) {
        this.droneMapper = droneMapper;
        this.aiAttributeService = aiAttributeService;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(DroneCreateRequest request) {
        resolveStatusForWrite(request, null);
        Drone drone = buildForCreate(request);
        drone.setCreatedAt(LocalDateTime.now());
        drone.setUpdatedAt(LocalDateTime.now());
        if (droneMapper.insert(drone) <= 0) {
            throw new BusinessException("新增无人机失败");
        }
        return drone.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long update(Long id, DroneCreateRequest request) {
        Drone existing = droneMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("无人机不存在");
        }
        resolveStatusForWrite(request, existing);
        Drone drone = buildForUpdate(existing, request);
        drone.setCreatedAt(existing.getCreatedAt());
        drone.setUpdatedAt(LocalDateTime.now());
        if (droneMapper.update(drone) <= 0) {
            throw new BusinessException("更新无人机失败");
        }
        return id;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (droneMapper.deleteById(id) <= 0) {
            throw new BusinessException("删除无人机失败");
        }
    }

    @Override
    public Drone getById(Long id) {
        Drone drone = droneMapper.selectById(id);
        if (drone == null) {
            throw new BusinessException("无人机不存在");
        }
        return drone;
    }

    @Override
    public List<Drone> search(String keyword) {
        return droneMapper.selectByKeyword(keyword);
    }

    /** 写入前校验并补全状态，空值时新增默认 ACTIVE、编辑保留原值 */
    private void resolveStatusForWrite(DroneCreateRequest request, Drone existing) {
        String status = request.getStatus();
        if (!StringUtils.hasText(status)) {
            if (existing != null) {
                request.setStatus(existing.getStatus());
            } else {
                request.setStatus("ACTIVE");
            }
        }
        if (!ALLOWED_STATUSES.contains(request.getStatus())) {
            throw new BusinessException("状态不合法，允许值：ACTIVE、MAINTENANCE、RETIRED");
        }
    }

    private Drone buildForCreate(DroneCreateRequest request) {
        Drone drone = new Drone();
        drone.setDroneCode(request.getDroneCode());
        drone.setModel(request.getModel());
        drone.setUsageScenario(request.getUsageScenario());
        drone.setPayloadKg(request.getPayloadKg());
        drone.setEnduranceMinutes(request.getEnduranceMinutes());
        drone.setStatus(request.getStatus());
        applyAiAttributes(drone, request, null);
        return drone;
    }

    private Drone buildForUpdate(Drone existing, DroneCreateRequest request) {
        Drone drone = new Drone();
        drone.setId(existing.getId());
        drone.setDroneCode(existing.getDroneCode()); // 编号创建后不可修改
        drone.setModel(request.getModel());
        drone.setUsageScenario(request.getUsageScenario());
        drone.setPayloadKg(request.getPayloadKg());
        drone.setEnduranceMinutes(request.getEnduranceMinutes());
        drone.setStatus(request.getStatus());
        applyAiAttributes(drone, request, existing);
        return drone;
    }

    /**
     * 根据编辑模式处理 AI 属性。
     * 新增：默认有手工 JSON 则用手工，否则自动生成。
     * 编辑：默认保留现有；可切换为重生成或手工覆盖。
     */
    private void applyAiAttributes(Drone drone, DroneCreateRequest request, Drone existingOrNull) {
        boolean isUpdate = existingOrNull != null;
        AiAttributesEditMode mode = request.getAiAttributesMode();
        if (!isUpdate) {
            // ===== 新增路径 =====
            if (mode == null) {
                mode = StringUtils.hasText(request.getAiAttributesJson())
                    ? AiAttributesEditMode.MANUAL
                    : AiAttributesEditMode.REGENERATE;
            }
            if (mode == AiAttributesEditMode.KEEP) {
                mode = AiAttributesEditMode.REGENERATE; // 新增时 KEEP 无意义，等同重生成
            }
            switch (mode) {
                case MANUAL:
                    assertManualJsonPresent(request.getAiAttributesJson());
                    drone.setAiAttributesJson(request.getAiAttributesJson().trim());
                    drone.setAiSource("MANUAL_OVERRIDE");
                    drone.setAiGeneratedAt(LocalDateTime.now());
                    break;
                case REGENERATE:
                default:
                    fillGeneratedAi(drone, request);
            }
            return;
        }

        // ===== 编辑路径 =====
        if (mode == null) {
            mode = AiAttributesEditMode.KEEP;
        }
        switch (mode) {
            case KEEP:
                drone.setAiAttributesJson(existingOrNull.getAiAttributesJson());
                drone.setAiSource(existingOrNull.getAiSource());
                drone.setAiGeneratedAt(existingOrNull.getAiGeneratedAt());
                break;
            case REGENERATE:
                fillGeneratedAi(drone, request);
                break;
            case MANUAL:
                assertManualJsonPresent(request.getAiAttributesJson());
                drone.setAiAttributesJson(request.getAiAttributesJson().trim());
                drone.setAiSource("MANUAL_OVERRIDE");
                drone.setAiGeneratedAt(LocalDateTime.now());
                break;
            default:
                throw new BusinessException("不支持的 AI 属性编辑模式");
        }
    }

    /** 调用 AI 服务生成属性 JSON 并写入实体 */
    private void fillGeneratedAi(Drone drone, DroneCreateRequest request) {
        AiGenerateRequest aiRequest = new AiGenerateRequest();
        aiRequest.setModel(request.getModel());
        aiRequest.setUsageScenario(request.getUsageScenario());
        aiRequest.setPayloadKg(request.getPayloadKg());
        aiRequest.setEnduranceMinutes(request.getEnduranceMinutes());
        drone.setAiAttributesJson(aiAttributeService.generateAttributes(aiRequest));
        drone.setAiSource("RULE_BASED_AI");
        drone.setAiGeneratedAt(LocalDateTime.now());
    }

    /** 校验手工 JSON 不为空且格式合法 */
    private void assertManualJsonPresent(String json) {
        if (!StringUtils.hasText(json)) {
            throw new BusinessException("手工覆盖模式下 AI 属性 JSON 不能为空");
        }
        try {
            objectMapper.readTree(json.trim());
        } catch (Exception ex) {
            throw new BusinessException("AI 属性 JSON 格式无效");
        }
    }
}
