const API = '';

let features = [];
let agents = [];
let selectedFeature = null;
let selectedScenario = null;
let selectedAgent = null;
let currentEventSource = null;
let isRunning = false;
let resultMode = 'live'; // 'live' or 'history'
let historyData = [];
let historyFilterFailed = false;

// --- Init ---
document.addEventListener('DOMContentLoaded', () => {
    loadFeatures();
    loadAgents();
    pollStatus();
});

// --- Status ---
function updateStatus(running) {
    isRunning = running;
    const el = document.getElementById('status');
    if (running) {
        el.textContent = '● Running';
        el.style.color = '#e94560';
    } else {
        el.textContent = '● Idle';
        el.style.color = '#53d8a8';
    }
}

function pollStatus() {
    fetch(`${API}/api/run/status`)
        .then(r => r.json())
        .then(d => updateStatus(d.running))
        .catch(() => {})
        .finally(() => setTimeout(pollStatus, 3000));
}

// --- API calls ---
async function loadFeatures() {
    const el = document.getElementById('feature-list');
    el.innerHTML = '<div class="loading">Loading features</div>';
    try {
        const res = await fetch(`${API}/api/features`);
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        const data = await res.json();
        features = data.features || [];
        renderFeatureList();
    } catch (e) {
        el.innerHTML = `<div class="empty">Failed to load features</div><div style="text-align:center"><button class="retry-btn" onclick="loadFeatures()">Retry</button></div>`;
    }
}

async function loadAgents() {
    const el = document.getElementById('agent-list');
    el.innerHTML = '<div class="loading">Loading agents</div>';
    try {
        const res = await fetch(`${API}/api/agents`);
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        const data = await res.json();
        agents = data.agents || [];
        renderAgentList();
    } catch (e) {
        el.innerHTML = `<div class="empty">Failed to load agents</div><div style="text-align:center"><button class="retry-btn" onclick="loadAgents()">Retry</button></div>`;
    }
}

function renderAgentList() {
    const el = document.getElementById('agent-list');
    el.innerHTML = agents.map(a => `
        <div class="agent-item ${selectedAgent === a.name ? 'active' : ''}" data-name="${escapeHtml(a.name)}">
            <div class="name">${escapeHtml(a.name)}</div>
        </div>
    `).join('');
    el.querySelectorAll('.agent-item').forEach(item => {
        item.addEventListener('click', () => selectAgent(item.dataset.name));
    });
}

function selectAgent(name) {
    if (selectedAgent === name) {
        selectedAgent = null;
        renderAgentList();
        const feature = features.find(f => f.uri === selectedFeature);
        if (feature) renderScenarioDetail(feature);
        return;
    }
    selectedAgent = name;
    selectedScenario = null;
    renderAgentList();
    const agent = agents.find(a => a.name === name);
    if (agent) renderAgentDetail(agent);
}

function renderAgentDetail(agent) {
    const el = document.getElementById('scenario-detail');
    let html = `<div class="agent-detail">`;
    html += `<div class="agent-detail-name">${escapeHtml(agent.name)}</div>`;
    html += `<div class="agent-detail-class">${escapeHtml(agent.className)}</div>`;

    const props = agent.properties || {};
    const keys = Object.keys(props);
    const sensitiveKeys = ['password', 'secret', 'token', 'apikey', 'api_key', 'accesstoken', 'access_token'];
    if (keys.length > 0) {
        html += '<div class="agent-detail-props">';
        keys.forEach(k => {
            const isSensitive = sensitiveKeys.some(sk => k.toLowerCase().includes(sk));
            const displayVal = isSensitive ? '••••••' : escapeHtml(props[k]);
            html += `<div class="prop-row"><span class="prop-key">${escapeHtml(k)}</span><span class="prop-val">${displayVal}</span></div>`;
        });
        html += '</div>';
    } else {
        html += '<div class="agent-detail-empty">No additional properties</div>';
    }

    html += '</div>';
    el.innerHTML = html;
}

// --- Render ---
function renderFeatureList() {
    const el = document.getElementById('feature-list');
    el.innerHTML = features.map(f => `
        <div class="feature-item ${selectedFeature === f.uri ? 'active' : ''}" data-uri="${escapeHtml(f.uri)}">
            <div class="name">${escapeHtml(f.name)}</div>
            <div class="count">${f.scenarios.length} scenario${f.scenarios.length !== 1 ? 's' : ''}</div>
        </div>
    `).join('');
    el.querySelectorAll('.feature-item').forEach(item => {
        item.addEventListener('click', () => selectFeature(item.dataset.uri));
    });
}

function selectFeature(uri) {
    selectedFeature = uri;
    selectedScenario = null;
    selectedAgent = null;
    renderFeatureList();
    renderAgentList();
    const feature = features.find(f => f.uri === uri);
    if (!feature) return;
    renderScenarioDetail(feature);
}

function renderScenarioDetail(feature) {
    const el = document.getElementById('scenario-detail');
    let html = '';

    feature.scenarios.forEach((s, i) => {
        html += `
            <div class="scenario-section">
                <div class="scenario-block ${selectedScenario === i ? 'active' : ''}" onclick="selectScenario(${i})">
                    <div class="scenario-name">${escapeHtml(s.name)}</div>
                    <div class="scenario-meta">
                        <span>${escapeHtml(s.keyword)}</span> · Line ${s.line}
                        ${s.tags && s.tags.length > 0 ? s.tags.map(t => `<span class="tag">@${escapeHtml(t)}</span>`).join('') : ''}
                    </div>
                </div>
            </div>
        `;
    });

    html += `
        <div class="actions">
            <button class="btn-run" id="btn-run-all" onclick="runAllScenarios()" ${selectedFeature === null ? 'disabled' : ''}>
                \u25B6 Run All (${feature.scenarios.length})
            </button>
            <button class="btn-run" id="btn-run" onclick="runScenario()" ${selectedScenario === null ? 'disabled' : ''} style="margin-top:6px;background:#0f3460">
                ${selectedScenario !== null ? '\u25B6 Run Selected' : 'Select a scenario'}
            </button>
        </div>
    `;

    if (feature.content) {
        html += '<div class="divider">Gherkin Source</div>';
        html += '<pre class="gherkin-source">';
        const lines = feature.content.split('\n');
        lines.forEach((line, idx) => {
            const lineNum = idx + 1;
            const isScenarioLine = feature.scenarios.some(s => s.line === lineNum);
            html += `<span class="line ${isScenarioLine && selectedScenario !== null && feature.scenarios[selectedScenario]?.line === lineNum ? 'active' : ''}" onclick="onSourceLineClick(${lineNum})">`;
            html += `<span class="line-num">${lineNum}</span> `;
            html += highlightGherkin(line);
            html += '</span>\n';
        });
        html += '</pre>';
    }

    el.innerHTML = html;
}

function selectScenario(index) {
    selectedScenario = index;
    const feature = features.find(f => f.uri === selectedFeature);
    if (feature) renderScenarioDetail(feature);
}

function onSourceLineClick(lineNum) {
    const feature = features.find(f => f.uri === selectedFeature);
    if (!feature) return;
    const idx = feature.scenarios.findIndex(s => s.line === lineNum);
    if (idx !== -1) selectScenario(idx);
}

function highlightGherkin(line) {
    let escaped = escapeHtml(line);
    escaped = escaped.replace(/^(Feature|Scenario|Scenario Outline|Background|Examples|Given|When|Then|And|But)\b/g,
        '<span class="kw">$1</span>');
    escaped = escaped.replace(/(@\S+)/g, '<span class="tag-inline">$1</span>');
    escaped = escaped.replace(/"([^"]*)"/g, '<span class="str">"$1"</span>');
    escaped = escaped.replace(/\|/g, '<span class="pipe">|</span>');
    return escaped;
}

// --- Run ---
async function runAllScenarios() {
    if (selectedFeature === null) return;

    // Auto-switch to live mode
    if (resultMode !== 'live') switchMode('live');

    const feature = features.find(f => f.uri === selectedFeature);
    if (!feature) return;

    if (currentEventSource) {
        currentEventSource.close();
        currentEventSource = null;
    }

    const btn = document.getElementById('btn-run-all');
    const btnRun = document.getElementById('btn-run');
    if (btn) { btn.disabled = true; btn.textContent = 'Running...'; }
    if (btnRun) { btnRun.disabled = true; }

    const resultsEl = document.getElementById('results');
    resultsEl.innerHTML = `
        <div class="scenario-result-header">All Scenarios - ${escapeHtml(feature.name)}</div>
        <div class="result-item"><span class="status-icon pending">&#9711;</span> <span class="text">Waiting...</span></div>
    `;

    try {
        const statusRes = await fetch(`${API}/api/run/status`);
        const statusData = await statusRes.json();
        if (statusData.running) {
            resultsEl.innerHTML += `<div class="error-block connection">A test is already running</div>`;
            if (btn) { btn.disabled = false; btn.textContent = `\u25B6 Run All (${feature.scenarios.length})`; }
            if (btnRun) { btnRun.disabled = selectedScenario === null; }
            return;
        }
    } catch (e) {}

    const url = `${API}/api/run/stream?feature=${encodeURIComponent(selectedFeature)}`;
    const eventSource = new EventSource(url);
    currentEventSource = eventSource;
    updateStatus(true);

    eventSource.onmessage = (event) => {
        const data = JSON.parse(event.data);
        if (data.type === 'RUN_START') {
            resultsEl.innerHTML = `<div class="scenario-result-header">All Scenarios - ${escapeHtml(feature.name)}</div><div class="result-item"><span class="status-icon pending">&#9711;</span> <span class="text">Executing...</span></div>`;
        } else if (data.type === 'SCENARIO_START') {
            resultsEl.innerHTML += `<div class="scenario-result-header">${escapeHtml(data.name)}</div>`;
        } else if (data.type === 'STEP') {
            addStepResult(resultsEl, data);
        } else if (data.type === 'SCENARIO_END') {
            const headers = resultsEl.querySelectorAll('.scenario-result-header');
            const header = headers[headers.length - 1];
            if (header && header !== headers[0]) {
                header.classList.toggle('passed', data.status === 'PASSED');
                header.textContent = `${header.textContent} - ${data.status} (${data.duration}ms)`;
            }
        } else if (data.type === 'DONE') {
            closeRunAll(btn, btnRun);
        } else if (data.type === 'ERROR') {
            resultsEl.innerHTML += `<div class="error-block">${escapeHtml(data.error)}</div>`;
            closeRunAll(btn, btnRun);
        }
    };

    eventSource.onerror = () => {
        resultsEl.innerHTML += '<div class="error-block connection">Connection lost — server may have crashed</div>';
        closeRunAll(btn, btnRun);
    };
}

function closeRunAll(btn, btnRun) {
    if (currentEventSource) {
        currentEventSource.close();
        currentEventSource = null;
    }
    updateStatus(false);
    if (btn) { btn.disabled = false; btn.textContent = `\u25B6 Run All (${features.find(f => f.uri === selectedFeature)?.scenarios.length || 0})`; }
    if (btnRun) { btnRun.disabled = selectedScenario === null; }
}

async function runScenario() {
    if (selectedFeature === null || selectedScenario === null) return;

    // Auto-switch to live mode
    if (resultMode !== 'live') switchMode('live');

    const feature = features.find(f => f.uri === selectedFeature);
    if (!feature) return;
    const scenario = feature.scenarios[selectedScenario];
    if (!scenario) return;

    // Close any existing connection
    if (currentEventSource) {
        currentEventSource.close();
        currentEventSource = null;
    }

    const btn = document.getElementById('btn-run');
    btn.disabled = true;
    btn.textContent = 'Running...';

    const resultsEl = document.getElementById('results');
    resultsEl.innerHTML = `
        <div class="scenario-result-header">${escapeHtml(scenario.name)}</div>
        <div class="result-item"><span class="status-icon pending">&#9711;</span> <span class="text">Waiting...</span></div>
    `;

    // Check if a test is already running
    try {
        const statusRes = await fetch(`${API}/api/run/status`);
        const statusData = await statusRes.json();
        if (statusData.running) {
            resultsEl.innerHTML += `<div class="error-block connection">A test is already running</div>`;
            btn.disabled = false;
            btn.textContent = '\u25B6 Run';
            return;
        }
    } catch (e) {
        // ignore status check failure, proceed with EventSource
    }

    const url = `${API}/api/run/stream?feature=${encodeURIComponent(selectedFeature)}&line=${scenario.line}`;
    const eventSource = new EventSource(url);
    currentEventSource = eventSource;
    updateStatus(true);

    eventSource.onmessage = (event) => {
        const data = JSON.parse(event.data);

        if (data.type === 'RUN_START') {
            resultsEl.innerHTML = `<div class="scenario-result-header">${escapeHtml(scenario.name)}</div><div class="result-item"><span class="status-icon pending">&#9711;</span> <span class="text">Executing...</span></div>`;
        } else if (data.type === 'SCENARIO_START') {
            resultsEl.innerHTML = `<div class="scenario-result-header">${escapeHtml(data.name)}</div>`;
        } else if (data.type === 'STEP') {
            addStepResult(resultsEl, data);
        } else if (data.type === 'SCENARIO_END') {
            const header = resultsEl.querySelector('.scenario-result-header');
            if (header) {
                header.classList.toggle('passed', data.status === 'PASSED');
                header.textContent = `${header.textContent} - ${data.status} (${data.duration}ms)`;
            }
            closeRun(btn);
        } else if (data.type === 'ERROR') {
            resultsEl.innerHTML += `<div class="error-block">${escapeHtml(data.error)}</div>`;
            closeRun(btn);
        } else if (data.type === 'DONE') {
            closeRun(btn);
        }
    };

    eventSource.onerror = () => {
        resultsEl.innerHTML += '<div class="error-block connection">Connection lost — server may have crashed</div>';
        closeRun(btn);
    };
}

function closeRun(btn) {
    if (currentEventSource) {
        currentEventSource.close();
        currentEventSource = null;
    }
    updateStatus(false);
    btn.disabled = false;
    btn.textContent = '\u25B6 Run';
}

function addStepResult(container, data) {
    const icon = data.status === 'PASSED' ? '\u2713' : data.status === 'FAILED' ? '\u2717' : '\u25CB';
    const statusClass = data.status.toLowerCase();
    container.innerHTML += `
        <div class="result-item">
            <span class="status-icon ${statusClass}">${icon}</span>
            <span class="keyword">${escapeHtml(data.keyword)}</span>
            <span class="text">${escapeHtml(data.text)}</span>
            <span class="duration">${data.duration}ms</span>
        </div>
    `;
    if (data.error) {
        container.innerHTML += `<div class="error-block">${escapeHtml(data.error)}</div>`;
    }
}

function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// --- History Mode ---

function switchMode(mode) {
    resultMode = mode;
    document.getElementById('tab-live').classList.toggle('active', mode === 'live');
    document.getElementById('tab-history').classList.toggle('active', mode === 'history');

    const resultsEl = document.getElementById('results');
    if (mode === 'history') {
        loadHistory();
    } else {
        resultsEl.innerHTML = '<div class="empty">Select a scenario and click Run</div>';
    }
}

function formatTime(ts) {
    const d = new Date(ts);
    const now = new Date();
    const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
    const yesterday = new Date(today - 86400000);
    const fileDate = new Date(d.getFullYear(), d.getMonth(), d.getDate());

    const time = d.toTimeString().substring(0, 5);

    if (fileDate.getTime() === today.getTime()) return time;
    if (fileDate.getTime() === yesterday.getTime()) return '\u6628\u5929 ' + time;
    return `${d.getMonth() + 1}\u6708${d.getDate()}\u65e5 ${time}`;
}

function groupByDate(items) {
    const now = new Date();
    const today = new Date(now.getFullYear(), now.getMonth(), now.getDate()).getTime();
    const yesterday = today - 86400000;

    const groups = { today: [], yesterday: [], earlier: [] };
    items.forEach(item => {
        const dayStart = new Date(item.start);
        dayStart.setHours(0, 0, 0, 0);
        if (dayStart.getTime() >= today) groups.today.push(item);
        else if (dayStart.getTime() >= yesterday) groups.yesterday.push(item);
        else groups.earlier.push(item);
    });
    return groups;
}

async function loadHistory() {
    const resultsEl = document.getElementById('results');
    resultsEl.innerHTML = '<div class="loading">Loading history</div>';

    try {
        const res = await fetch(`${API}/api/results/history?limit=100`);
        if (!res.ok) {
            const err = await res.json().catch(() => ({}));
            resultsEl.innerHTML = `<div class="error-block">${escapeHtml(err.error || 'Failed to load history')}</div>`;
            return;
        }
        const data = await res.json();
        historyData = data.data || [];
        renderHistoryList();
    } catch (e) {
        resultsEl.innerHTML = '<div class="error-block connection">Failed to load history</div>';
    }
}

function renderHistoryList() {
    const resultsEl = document.getElementById('results');
    let filtered = historyFilterFailed
        ? historyData.filter(h => h.status === 'failed' || h.status === 'broken')
        : historyData;

    if (filtered.length === 0) {
        resultsEl.innerHTML = `<div class="empty">${historyFilterFailed ? 'No failed tests found' : 'No history yet'}</div>`;
        return;
    }

    const groups = groupByDate(filtered);
    let html = '<div class="history-filters">';
    html += `<span class="history-filter-btn ${historyFilterFailed ? 'active' : ''}" onclick="toggleFailedFilter()">${historyFilterFailed ? '\u2713 ' : ''}Failed only</span>`;
    html += '</div>';

    if (groups.today.length > 0) {
        html += '<div class="history-group-label">Today</div>';
        groups.today.forEach(item => html += renderHistoryItem(item));
    }
    if (groups.yesterday.length > 0) {
        html += '<div class="history-group-label">Yesterday</div>';
        groups.yesterday.forEach(item => html += renderHistoryItem(item));
    }
    if (groups.earlier.length > 0) {
        html += '<div class="history-group-label">Earlier</div>';
        groups.earlier.forEach(item => html += renderHistoryItem(item));
    }

    resultsEl.innerHTML = html;
}

function renderHistoryItem(item) {
    const statusClass = (item.status || '').toLowerCase();
    const icon = statusClass === 'passed' ? '\u2713' : statusClass === 'failed' || statusClass === 'broken' ? '\u2717' : '\u25CB';
    return `<div class="history-item" onclick="showHistoryDetail('${item.uuid}')">
        <span class="hi-status ${statusClass}">${icon}</span>
        <div class="hi-info">
            <div class="hi-name">${escapeHtml(item.name)}</div>
            <div class="hi-meta">${escapeHtml(item.feature || '')} \u00B7 ${formatTime(item.start)}</div>
        </div>
        <span class="hi-duration">${item.duration >= 1000 ? (item.duration / 1000).toFixed(1) + 's' : item.duration + 'ms'}</span>
    </div>`;
}

function toggleFailedFilter() {
    historyFilterFailed = !historyFilterFailed;
    renderHistoryList();
}

async function showHistoryDetail(uuid) {
    const resultsEl = document.getElementById('results');
    resultsEl.innerHTML = '<div class="loading">Loading detail</div>';

    try {
        const res = await fetch(`${API}/api/results/${uuid}`);
        if (!res.ok) {
            const err = await res.json().catch(() => ({}));
            resultsEl.innerHTML = `<div class="error-block">${escapeHtml(err.error || 'Not found')}</div>`;
            return;
        }
        const data = await res.json();
        renderHistoryDetail(data, uuid);
    } catch (e) {
        resultsEl.innerHTML = '<div class="error-block connection">Failed to load detail</div>';
    }
}

function renderHistoryDetail(data, uuid) {
    const resultsEl = document.getElementById('results');
    const name = data.name || 'Unknown';
    const status = (data.status || '').toUpperCase();
    const start = data.start ? formatTime(data.start) : '';
    const duration = data.stop && data.start ? (data.stop - data.start) : 0;
    const durationStr = duration >= 1000 ? (duration / 1000).toFixed(1) + 's' : duration + 'ms';
    const statusClass = (data.status || '').toLowerCase();

    let html = '<div class="breadcrumb"><a onclick="loadHistory()">History</a> &rsaquo; <span>' + escapeHtml(name) + '</span></div>';

    html += '<div class="detail-header">';
    html += '<div class="detail-header-info">';
    html += '<div class="detail-header-name">' + escapeHtml(name) + '</div>';
    html += '<div class="detail-header-meta"><span class="status-' + statusClass + '">' + status + '</span> \u00B7 ' + durationStr + ' \u00B7 ' + start + '</div>';
    html += '</div>';
    html += '<div class="detail-actions">';
    html += '<button class="btn-sm" onclick="rerunFromHistory()">&8635; Rerun</button>';
    html += '</div>';
    html += '</div>';

    // Render steps recursively
    if (data.steps && data.steps.length > 0) {
        html += renderAllureSteps(data.steps);
    }

    if (data.statusDetails && data.statusDetails.message) {
        html += '<div class="error-block">' + escapeHtml(data.statusDetails.message) + '</div>';
    }

    resultsEl.innerHTML = html;
}

function renderAllureSteps(steps, indent) {
    indent = indent || 0;
    let html = '';
    steps.forEach(step => {
        const status = (step.status || '').toLowerCase();
        const icon = status === 'passed' ? '\u2713' : status === 'failed' || status === 'broken' ? '\u2717' : '\u25CB';
        const duration = step.stop && step.start ? step.stop - step.start : 0;
        const durationStr = duration >= 1000 ? (duration / 1000).toFixed(1) + 's' : duration > 0 ? duration + 'ms' : '';
        html += `<div class="result-item" style="padding-left:${12 + indent * 20}px">`;
        html += `<span class="status-icon ${status}">${icon}</span>`;
        html += `<span class="text">${escapeHtml(step.name || '')}</span>`;
        if (durationStr) html += `<span class="duration">${durationStr}</span>`;
        html += '</div>';
        if (step.statusDetails && step.statusDetails.message) {
            html += `<div style="padding-left:${12 + indent * 20}px"><div class="error-block">${escapeHtml(step.statusDetails.message)}</div></div>`;
        }
        if (step.steps && step.steps.length > 0) {
            html += renderAllureSteps(step.steps, indent + 1);
        }
    });
    return html;
}

function rerunFromHistory() {
    switchMode('live');
    if (selectedFeature !== null && selectedScenario !== null) {
        runScenario();
    }
}

// --- Allure ---
async function openAllureReport() {
    try {
        const res = await fetch(`${API}/api/allure/report`);
        if (!res.ok) {
            const text = await res.text();
            alert(text || 'Allure report not available. Run tests and generate the report first.');
            return;
        }
        window.open('/api/allure/report', '_blank');
    } catch (e) {
        alert('Failed to check Allure report status: ' + e.message);
    }
}
