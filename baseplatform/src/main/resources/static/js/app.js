/**
 * 公共 JS——alert 工具、登出、401 全局拦截
 */
(function (global, $) {
    'use strict';

    // ---- alert 工具 ----

    /** 在 #alert-area 中显示一条 success 消息，4 秒后自动消失 */
    global.showSuccess = function (msg) {
        var $el = $($('#tmpl-alert-success').html());
        $el.find('.alert-msg').text(msg);
        $('#alert-area').append($el);
        setTimeout(function () { $el.alert('close'); }, 4000);
    };

    /** 在 #alert-area 中显示一条 error 消息 */
    global.showError = function (msg) {
        var $el = $($('#tmpl-alert-error').html());
        $el.find('.alert-msg').text(msg);
        $('#alert-area').append($el);
    };

    // ---- 登出 ----

    $('#btn-logout').on('click', function () {
        $.ajax({
            type: 'POST',
            url: '/api/auth/logout',
            complete: function () {
                window.location.href = '/login';
            }
        });
    });

    // ---- 全局 401 拦截 ----

    $(document).ajaxError(function (event, jqXHR) {
        if (jqXHR.status === 401) {
            window.location.href = '/login';
        }
    });

})(window, jQuery);
