const API = '';

let features = [];
let selectedFeature = null;
let selectedScenario = null;

// --- Init ---
document.addEventListener('DOMContentLoaded', () => {
    loadFeatures();
    loadAgents();
});

// --- API calls ---
async function loadFeatures() {
    try {
        const res = await fetch(`${API}/api/features`);
        const data = await res.json();
        features = data.features || [];
        renderFeatureList();
    } catch (e) {
        document.getElementById('feature-list').innerHTML = '<div class="empty">Failed to load features</div>';
    }
}

async function loadAgents() {
    try {
        const res = await fetch(`${API}/api/agents`);
        const data = await res.json();
        const agents = data.agents || [];
        const el = document.getElementById('agent-list');
        el.innerHTML = agents.map(a => `<div class="agent-item"><span class="name">${a}</span></div>`).join('');
    } catch (e) {
        // ignore
    }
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
    renderFeatureList();
    const feature = features.find(f => f.uri === uri);
    if (!feature) return;
    renderScenarioDetail(feature);
}

function renderScenarioDetail(feature) {
    const el = document.getElementById('scenario-detail');
    let html = '';

    // Scenario list for selection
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

    // Gherkin source preview with clickable scenario lines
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
    // Keywords
    escaped = escaped.replace(/^(Feature|Scenario|Scenario Outline|Background|Examples|Given|When|Then|And|But)\b/g,
        '<span class="kw">$1</span>');
    // Tags
    escaped = escaped.replace(/(@\S+)/g, '<span class="tag-inline">$1</span>');
    // Strings in double quotes
    escaped = escaped.replace(/"([^"]*)"/g, '<span class="str">"$1"</span>');
    // Table pipes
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

    const btn = document.getElementById('btn-run');
    btn.disabled = true;
    btn.textContent = 'Running...';

    const resultsEl = document.getElementById('results');
    resultsEl.innerHTML = `
        <div class="scenario-result-header">${escapeHtml(scenario.name)}</div>
        <div class="result-item"><span class="status-icon pending">&#9711;</span> <span class="text">Waiting...</span></div>
    `;

    const url = `${API}/api/run/stream?feature=${encodeURIComponent(selectedFeature)}&line=${scenario.line}`;
    const eventSource = new EventSource(url);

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
            eventSource.close();
            btn.disabled = false;
            btn.textContent = '\u25B6 Run';
        } else if (data.type === 'ERROR') {
            resultsEl.innerHTML += `<div class="error-block">${escapeHtml(data.error)}</div>`;
            eventSource.close();
            btn.disabled = false;
            btn.textContent = '\u25B6 Run';
        } else if (data.type === 'DONE') {
            eventSource.close();
            btn.disabled = false;
            btn.textContent = '\u25B6 Run';
        }
    };

    eventSource.onerror = () => {
        resultsEl.innerHTML += '<div class="error-block">Connection lost</div>';
        eventSource.close();
        btn.disabled = false;
        btn.textContent = '\u25B6 Run';
    };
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
