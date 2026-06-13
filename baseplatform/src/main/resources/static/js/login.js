/**
 * 登录页逻辑
 */
(function ($) {
    'use strict';

    var $form = $('#login-form');
    var $btn = $('#btn-submit');

    $form.on('submit', function (e) {
        e.preventDefault();

        var username = $.trim($('#username').val());
        var password = $('#password').val();

        if (!username || !password) {
            showError('请输入用户名和密码');
            return;
        }

        // 禁用按钮，显示加载态
        $btn.prop('disabled', true)
            .html('<span class="glyphicon glyphicon-refresh gly-spin"></span> 登录中...');

        $.ajax({
            type: 'POST',
            url: '/api/auth/login',
            data: $.param({ username: username, password: password }),
            contentType: 'application/x-www-form-urlencoded;charset=UTF-8',
            dataType: 'json'
        }).done(function (resp) {
            if (resp.success) {
                window.location.href = '/drones';
            } else {
                showError(resp.message || '登录失败');
            }
        }).fail(function () {
            showError('登录请求失败，请稍后重试');
        }).always(function () {
            $btn.prop('disabled', false)
                .html('<span class="glyphicon glyphicon-log-in"></span> 登录');
        });
    });

})(jQuery);
