// ==UserScript==
// @name         同步本机 Cookie
// @namespace    https://github.com/SYSU-Tang
// @version      1.1
// @description  在脚本菜单中提供手动将中大儿本机保存的 Cookie 同步到内置浏览器的入口
// @author       SYSU-Tang
// @match        *://*/*
// @run-at       document-idle
// @grant        GM_registerMenuCommand
// @grant        GM_syncCookies
// @grant        GM_log
// ==/UserScript==

(function () {
    'use strict';

    function syncCookies() {
        try {
            if (typeof GM_syncCookies !== 'function') {
                return;
            }
            const result = GM_syncCookies() || {};
            const hosts = result.hosts || 0;
            const cookies = result.cookies || 0;
            if (typeof GM_log === 'function') {
                GM_log('已同步 ' + hosts + ' 个站点、' + cookies + ' 条 Cookie');
            }
            if (cookies > 0) {
                location.reload();
            }
        } catch (e) {
            console.error('Cookie sync failed:', e);
        }
    }

    if (typeof GM_registerMenuCommand === 'function') {
        GM_registerMenuCommand('同步本机 Cookie 到浏览器', syncCookies);
    }
})();
