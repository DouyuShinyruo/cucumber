const API = '';

let features = [];
let agents = [];
let selectedFeature = null;
let selectedScenario = null;
let selectedAgent = null;
let currentEventSource = null;

// --- Init ---
document.addEventListener('DOMContentLoaded', () => {
    loadFeatures();
    loadAgents();
});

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
    try {
        const res = await fetch(`${API}/api/agents`);
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        const data = await res.json();
        agents = data.agents || [];
        renderAgentList();
    } catch (e) {
        el.innerHTML = '<div style="color:#555;font-size:11px;padding:4px 12px">Failed to load agents</div>';
    }
}

function renderAgentList() {
    const el = document.getElementById('agent-list');
    el.innerHTML = agents.map(a => `
        <div class="agent-item ${selectedAgent === a.name ? 'active' : ''}" onclick="selectAgent('${a.name}')">
            <div class="name">${escapeHtml(a.name)}</div>
        </div>
    `).join('');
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
    if (keys.length > 0) {
        html += '<div class="agent-detail-props">';
        keys.forEach(k => {
            html += `<div class="prop-row"><span class="prop-key">${escapeHtml(k)}</span><span class="prop-val">${escapeHtml(props[k])}</span></div>`;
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
        <div class="feature-item ${selectedFeature === f.uri ? 'active' : ''}" onclick="selectFeature('${f.uri}')">
            <div class="name">${escapeHtml(f.name)}</div>
            <div class="count">${f.scenarios.length} scenario${f.scenarios.length !== 1 ? 's' : ''}</div>
        </div>
    `).join('');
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
            <button class="btn-run" id="btn-run" onclick="runScenario()" ${selectedScenario === null ? 'disabled' : ''}>
                ${selectedScenario !== null ? '\u25B6 Run' : 'Select a scenario'}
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
async function runScenario() {
    if (selectedFeature === null || selectedScenario === null) return;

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
