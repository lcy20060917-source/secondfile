/**
 * 无人机表单页逻辑——新增和编辑共用
 */
(function ($) {
    'use strict';

    var $form = $('#drone-form');
    var $isEdit = $('#is-edit');
    var isEdit = $isEdit.data('value') === 'true';
    var droneId = isEdit ? Number($('#drone-id').data('value')) : null;
    var loadedUpdatedAt = null; // 乐观并发控制的时间戳

    var $aiModeRadios = $('input[name="ai-mode"]');
    var $aiJson = $('#ai-json');
    var $btnSave = $('#btn-save');

    // ---- AI 模式切换：手工模式才允许编辑 JSON ----
    $aiModeRadios.on('change', function () {
        var mode = $aiModeRadios.filter(':checked').val();
        if (mode === 'MANUAL') {
            $aiJson.prop('disabled', false);
            $aiJson.attr('placeholder', '{"key": "value"}');
        } else {
            $aiJson.prop('disabled', true);
            $aiJson.attr('placeholder', '自动模式无需填写');
        }
    });

    // ---- 表单提交 ----
    $form.on('submit', function (e) {
        e.preventDefault();

        // 1. 数字校验
        var payloadKg = parseFloat($('#payload-kg').val());
        var enduranceMinutes = parseInt($('#endurance-minutes').val(), 10);

        if (isNaN(payloadKg) || payloadKg < 0 || payloadKg > 500) {
            showError('载重须在 0～500 kg 之间');
            return;
        }
        if (isNaN(enduranceMinutes) || enduranceMinutes < 1 || enduranceMinutes > 720) {
            showError('续航须在 1～720 分钟之间');
            return;
        }

        // 2. 手工模式 JSON 校验
        var aiMode = $aiModeRadios.filter(':checked').val();
        var aiJson = $.trim($aiJson.val());
        if (aiMode === 'MANUAL') {
            if (!aiJson) {
                showError('手工模式下请填写 AI 属性 JSON');
                return;
            }
            try {
                JSON.parse(aiJson);
            } catch (ex) {
                showError('AI 属性 JSON 无效：' + ex.message);
                return;
            }
        }

        // 3. 构建请求体
        var payload = {
            droneCode: $.trim($('#drone-code').val()),
            model: $.trim($('#model').val()),
            usageScenario: $.trim($('#usage-scenario').val()),
            payloadKg: payloadKg,
            enduranceMinutes: enduranceMinutes,
            status: $('#status').val(),
            aiAttributesMode: aiMode,
            aiAttributesJson: aiJson
        };

        // 4. 编辑模式先做乐观并发检查
        if (isEdit) {
            doSaveWithCheck(payload);
        } else {
            doSave(payload);
        }
    });

    /** 直接保存 */
    function doSave(payload) {
        $btnSave.prop('disabled', true)
            .html('<span class="glyphicon glyphicon-refresh gly-spin"></span> 保存中...');

        var opts = {
            type: isEdit ? 'PUT' : 'POST',
            url: isEdit ? '/api/drones/' + droneId : '/api/drones',
            contentType: 'application/json',
            data: JSON.stringify(payload)
        };

        $.ajax(opts)
            .done(function (resp) {
                if (resp.success) {
                    window.location.href = '/drones';
                } else {
                    showError(resp.message || '保存失败');
                }
            })
            .fail(function () {
                showError('保存失败，请稍后重试');
            })
            .always(function () {
                $btnSave.prop('disabled', false);
                var label = isEdit ? '更新' : '保存';
                $btnSave.html('<span class="glyphicon glyphicon-ok"></span> ' + label);
            });
    }

    /** 编辑模式：乐观并发检查后再保存 */
    function doSaveWithCheck(payload) {
        $.getJSON('/api/drones/' + droneId)
            .done(function (resp) {
                if (!resp.success) {
                    showError(resp.message || '无法校验并发修改');
                    return;
                }
                var latest = resp.data && resp.data.updatedAt;
                if (loadedUpdatedAt && latest && String(latest) !== String(loadedUpdatedAt)) {
                    if (!confirm('该无人机数据可能已被他人修改，仍要保存吗？')) return;
                }
                doSave(payload);
            })
            .fail(function () {
                showError('校验失败，请稍后重试');
            });
    }

    // ---- AI 来源标签映射 ----
    function aiSourceLabel(code) {
        if (code === 'MANUAL_OVERRIDE') return '手工覆盖';
        if (code === 'RULE_BASED_AI')   return '规则生成';
        return code || '—';
    }

    function formatTs(ts) {
        if (!ts) return '—';
        return ts.replace('T', ' ').replace(/\.\d+$/, '');
    }

    // ---- 编辑模式：加载详情 ----
    function loadDetail() {
        if (!isEdit) return;

        $('#loading-detail').show();
        $.getJSON('/api/drones/' + droneId)
            .done(function (resp) {
                if (!resp.success || !resp.data) {
                    showError(resp.message || '加载失败');
                    return;
                }
                var d = resp.data;
                loadedUpdatedAt = d.updatedAt;

                // 填充表单
                $('#drone-code').val(d.droneCode);
                $('#model').val(d.model);
                $('#usage-scenario').val(d.usageScenario);
                $('#payload-kg').val(d.payloadKg);
                $('#endurance-minutes').val(d.enduranceMinutes);
                $('#status').val(d.status || 'ACTIVE');
                $aiJson.val(d.aiAttributesJson || '');

                // 显示 AI 来源信息
                if (d.aiSource) {
                    $('#ai-source-text').text(
                        '当前 AI 来源：' + aiSourceLabel(d.aiSource) +
                        '（' + d.aiSource + '）' +
                        ' · 生成时间：' + formatTs(d.aiGeneratedAt)
                    );
                    $('#ai-source-info').show();
                }

                // 标题副文本
                $('#drone-code-sub').text('— 编号 ' + d.droneCode).show();
            })
            .fail(function () {
                showError('加载详情失败');
            })
            .always(function () {
                $('#loading-detail').hide();
            });
    }

    loadDetail();

})(jQuery);
