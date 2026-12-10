// ===================================================================
// PLACEMENT DSA - MAIN JAVASCRIPT UTILITIES & DARK THEME INTERACTION
// ===================================================================

document.addEventListener('DOMContentLoaded', () => {
    // 1. Tooltips initialization
    const tooltipTriggerList = document.querySelectorAll('[data-bs-toggle="tooltip"]');
    tooltipTriggerList.forEach(el => new bootstrap.Tooltip(el));

    // 2. Chart.js Dark Mode Global Settings
    if (typeof Chart !== 'undefined') {
        Chart.defaults.color = '#B8B4CC';
        Chart.defaults.borderColor = 'rgba(255, 255, 255, 0.08)';
        Chart.defaults.font.family = "'Inter', sans-serif";
    }

    // 2b. Fast Route Prefetch on Hover/Focus (strictly read-only navigation routes)
    const PREFETCH_SAFE_PATHS = new Set([
        '/', '/dashboard', '/daily-challenge', '/problems', '/companies',
        '/aptitude', '/aptitude/history', '/mock-interview', '/ai-assistant',
        '/paper-generator', '/my-papers', '/saved-papers', '/progress', '/account',
        '/admin', '/admin/dashboard', '/admin/users', '/admin/problems',
        '/admin/companies', '/admin/aptitude', '/admin/papers', '/admin/settings', '/admin/account',
        '/faq', '/help', '/privacy-policy', '/terms'
    ]);
    const prefetchedUrls = new Set();
    let prefetchTimer = null;

    function triggerPrefetch(anchor) {
        if (!anchor || !anchor.href) return;
        try {
            const url = new URL(anchor.href, window.location.origin);
            if (url.origin !== window.location.origin) return;
            if (!PREFETCH_SAFE_PATHS.has(url.pathname)) return;
            if (url.pathname === window.location.pathname && url.search === window.location.search) return;
            const targetUrl = url.pathname + url.search;
            if (prefetchedUrls.has(targetUrl)) return;

            prefetchedUrls.add(targetUrl);
            const link = document.createElement('link');
            link.rel = 'prefetch';
            link.as = 'document';
            link.href = targetUrl;
            document.head.appendChild(link);
        } catch (ignored) {}
    }

    document.addEventListener('pointerenter', (e) => {
        const target = e.target && e.target.closest ? e.target.closest('a[href]') : null;
        if (!target) return;
        clearTimeout(prefetchTimer);
        prefetchTimer = setTimeout(() => triggerPrefetch(target), 60);
    }, true);

    document.addEventListener('focusin', (e) => {
        const target = e.target && e.target.closest ? e.target.closest('a[href]') : null;
        if (target) triggerPrefetch(target);
    });

    // 2c. Instant Visual Progress Bar on Same-Origin Page Navigation
    const navBar = document.createElement('div');
    navBar.className = 'page-nav-progress';
    navBar.setAttribute('aria-hidden', 'true');
    document.body.appendChild(navBar);

    let navResetTimer = null;
    function showNavProgress() {
        clearTimeout(navResetTimer);
        navBar.classList.add('active');
        navBar.style.width = '35%';
        requestAnimationFrame(() => {
            navBar.style.width = '78%';
        });
        navResetTimer = setTimeout(hideNavProgress, 8000);
    }

    function hideNavProgress() {
        clearTimeout(navResetTimer);
        navBar.classList.remove('active');
        navBar.style.width = '0';
    }

    window.addEventListener('pageshow', hideNavProgress);

    document.addEventListener('click', (e) => {
        if (e.defaultPrevented || e.metaKey || e.ctrlKey || e.shiftKey || e.altKey || e.button !== 0) return;
        const anchor = e.target && e.target.closest ? e.target.closest('a[href]') : null;
        if (!anchor || anchor.hasAttribute('download') || anchor.getAttribute('target') === '_blank') return;
        const hrefAttr = anchor.getAttribute('href') || '';
        if (hrefAttr.startsWith('#') || hrefAttr.startsWith('javascript:') || hrefAttr.startsWith('mailto:')) return;
        try {
            const url = new URL(anchor.href, window.location.origin);
            if (url.origin === window.location.origin) {
                showNavProgress();
            }
        } catch (ignored) {}
    });

    // 3. Toast notification utility
    window.showToast = function(title, message, type = 'info') {
        let toastContainer = document.getElementById('toast-container');
        if (!toastContainer) {
            toastContainer = document.createElement('div');
            toastContainer.id = 'toast-container';
            toastContainer.className = 'toast-container position-fixed bottom-0 end-0 p-3';
            toastContainer.style.zIndex = '9999';
            document.body.appendChild(toastContainer);
        }

        const bgClass = type === 'success' ? 'bg-success text-white' : 
                       (type === 'error' ? 'bg-danger text-white' : 'bg-primary text-white');

        const toastId = 'toast-' + Date.now();
        const toastHtml = `
            <div id="${toastId}" class="toast align-items-center ${bgClass} border-0 shadow-lg" role="alert" aria-live="assertive" aria-atomic="true">
                <div class="d-flex">
                    <div class="toast-body">
                        <strong>${title}:</strong> ${message}
                    </div>
                    <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
                </div>
            </div>
        `;
        toastContainer.insertAdjacentHTML('beforeend', toastHtml);
        const toastEl = document.getElementById(toastId);
        const bsToast = new bootstrap.Toast(toastEl, { delay: 4000 });
        bsToast.show();
        toastEl.addEventListener('hidden.bs.toast', () => toastEl.remove());
    };

    // 4. Copy to clipboard helper
    window.copyToClipboard = function(text, successMsg = 'Copied to clipboard!') {
        navigator.clipboard.writeText(text).then(() => {
            window.showToast('Copied', successMsg, 'success');
        }).catch(() => {
            window.showToast('Error', 'Unable to copy text', 'error');
        });
    };

    // 5. Stat Card Smooth Number Counter Animation
    const prefersReducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    if (!prefersReducedMotion) {
        document.querySelectorAll('.stat-counter').forEach(counter => {
            const target = +counter.getAttribute('data-target') || 0;
            const duration = 1200; // ms
            const stepTime = 20;
            const steps = duration / stepTime;
            const increment = target / steps;
            let current = 0;

            const timer = setInterval(() => {
                current += increment;
                if (current >= target) {
                    counter.innerText = target;
                    clearInterval(timer);
                } else {
                    counter.innerText = Math.ceil(current);
                }
            }, stepTime);
        });
    }
});
