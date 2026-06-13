/**
 * 无人机列表页逻辑
 */
(function ($) {
    'use strict';

    var $tbody = $('#drone-tbody');
    var $table = $('#drone-table');
    var $loading = $('#loading-indicator');
    var $count = $('#drone-count');
    var $keyword = $('#keyword');

    // 状态 → Bootstrap label 样式映射
    var STATUS_LABEL = {
        'ACTIVE':      'label label-success',
        'MAINTENANCE': 'label label-warning',
        'RETIRED':     'label label-default'
    };

    /** 渲染表格 */
    function renderTable(list) {
        $tbody.children().not('#row-empty').remove();

        if (!list || list.length === 0) {
            $('#row-empty').show();
            $table.hide();
            $count.text(0);
            return;
        }

        $('#row-empty').hide();
        $.each(list, function (i, d) {
            var $tr = $('<tr>');
            $tr.append($('<td>').text(d.id));
            $tr.append($('<td>').html('<strong>' + escapeHtml(d.droneCode) + '</strong>'));
            $tr.append($('<td>').text(d.model));
            $tr.append($('<td>').text(d.usageScenario));
            $tr.append($('<td>').text(d.payloadKg));
            $tr.append($('<td>').text(d.enduranceMinutes));
            $tr.append($('<td>').html(
                '<span class="' + (STATUS_LABEL[d.status] || STATUS_LABEL['RETIRED']) + '">'
                + escapeHtml(d.status) + '</span>'
            ));
            $tr.append($('<td>').html(
                '<a href="/drones/' + d.id + '/edit" class="btn btn-xs btn-info">'
                + '<span class="glyphicon glyphicon-pencil"></span> 编辑</a> '
                + '<button type="button" class="btn btn-xs btn-danger btn-delete" data-id="'
                + d.id + '">'
                + '<span class="glyphicon glyphicon-trash"></span> 删除</button>'
            ));
            $tbody.append($tr);
        });

        $count.text(list.length);
        $table.show();
    }

    /** 加载数据 */
    function loadDrones() {
        $loading.show();
        $table.hide();

        var kw = $.trim($keyword.val());
        $.getJSON('/api/drones', kw ? { keyword: kw } : {})
            .done(function (resp) {
                if (resp.success) {
                    renderTable(resp.data);
                } else {
                    showError(resp.message || '加载失败');
                }
            })
            .fail(function () {
                showError('查询失败，请稍后重试');
            })
            .always(function () {
                $loading.hide();
            });
    }

    // 搜索
    $('#search-form').on('submit', function (e) {
        e.preventDefault();
        loadDrones();
    });

    // 重置
    $('#btn-reset').on('click', function () {
        $keyword.val('');
        loadDrones();
    });

    // 删除（委派）
    $tbody.on('click', '.btn-delete', function () {
        var id = $(this).data('id');
        if (!confirm('确认删除该无人机吗？')) return;

        $.ajax({
            type: 'DELETE',
            url: '/api/drones/' + id
        }).done(function (resp) {
            if (resp.success) {
                showSuccess('删除成功');
                loadDrones();
            } else {
                showError(resp.message || '删除失败');
            }
        }).fail(function () {
            showError('删除失败，请稍后重试');
        });
    });

    /** 简易 HTML 转义 */
    function escapeHtml(text) {
        if (!text) return '';
        return String(text)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;');
    }

    // 初次加载
    loadDrones();

})(jQuery);
