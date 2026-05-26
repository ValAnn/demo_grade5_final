function bindFilter(formId, targetId, url, extra) {
    const form = document.getElementById(formId);
    const target = document.getElementById(targetId);
    if (!form || !target) return;
    const load = () => {
        const params = new URLSearchParams(new FormData(form));
        if (extra) Object.entries(extra).forEach(([k, v]) => params.set(k, v));
        const query = params.toString();
        history.replaceState(null, '', form.action + (query ? '?' + query : ''));
        fetch(url + (query ? '?' + query : ''), {headers: {'X-Requested-With': 'XMLHttpRequest'}})
            .then(r => r.text())
            .then(html => target.innerHTML = html);
    };
    form.querySelectorAll('input,select').forEach(el => {
        el.addEventListener('input', load);
        el.addEventListener('change', load);
    });
}
