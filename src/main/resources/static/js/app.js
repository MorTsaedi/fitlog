(function () {
    'use strict';

    var STORAGE_KEY = 'fitlog-theme';

    function currentTheme() {
        return document.documentElement.getAttribute('data-bs-theme') === 'dark' ? 'dark' : 'light';
    }

    function setIcon(theme) {
        var el = document.getElementById('themeToggleIcon');
        if (el) {
            el.textContent = theme === 'dark' ? '☀️' : '🌙';
        }
    }

    function highlightNav() {
        var path = window.location.pathname;
        document.querySelectorAll('[data-nav]').forEach(function (link) {
            var target = link.getAttribute('data-nav');
            var active = target === '/' ? path === '/' : path === target || path.indexOf(target + '/') === 0;
            if (active) {
                link.classList.add('active');
            }
        });
    }

    // Generic client-side search over items carrying a `data-search` attribute.
    function bindSearch(inputId, itemsSelector) {
        var input = document.getElementById(inputId);
        if (!input) return;
        input.addEventListener('input', function () {
            var q = input.value.trim().toLowerCase();
            document.querySelectorAll(itemsSelector).forEach(function (item) {
                var haystack = (item.getAttribute('data-search') || '').toLowerCase();
                item.classList.toggle('d-none', q.length > 0 && haystack.indexOf(q) === -1);
            });
        });
    }

    window.FitLog = {
        toggleTheme: function () {
            var next = currentTheme() === 'dark' ? 'light' : 'dark';
            document.documentElement.setAttribute('data-bs-theme', next);
            try { localStorage.setItem(STORAGE_KEY, next); } catch (e) { /* ignore */ }
            setIcon(next);
        },
        bindSearch: bindSearch
    };

    document.addEventListener('DOMContentLoaded', function () {
        setIcon(currentTheme());
        highlightNav();
    });
})();
