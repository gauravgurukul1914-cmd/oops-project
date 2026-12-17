import { api } from "./api.js";
import {
    closeModal,
    escapeHtml,
    formatBadge,
    formatMoney,
    openModal,
    renderLeaderboardTable,
    renderMatchCard,
    renderParticipantCard,
    renderTournamentCard,
    showToast,
    statusBadge
} from "./ui.js";

const state = {
    activeView: "dashboard",
    selectedTournamentId: null,
    detailTab: "matches",
    participantFormType: "SOLO",
    participantFilterType: "",
    tournamentsCache: [],
    matchesCache: []
};

async function init() {
    bindNavigation();
    bindGlobalActions();
    bindParticipantForm();
    bindFilters();
    await loadView("dashboard");
}

function bindNavigation() {
    document.querySelectorAll(".nav-tab").forEach(btn => {
        btn.addEventListener("click", () => {
            const view = btn.dataset.view;
            if (view === "tournaments") {
                state.selectedTournamentId = null;
            }
            loadView(view);
        });
    });

    document.querySelectorAll("[data-jump]").forEach(btn => {
        btn.addEventListener("click", () => loadView(btn.dataset.jump));
    });
}

function bindGlobalActions() {
    document.getElementById("modal-close").addEventListener("click", closeModal);
    document.getElementById("modal-backdrop").addEventListener("click", (e) => {
        if (e.target.id === "modal-backdrop") closeModal();
    });

    document.getElementById("btn-open-create-tournament").addEventListener("click", openCreateTournamentModal);
    document.getElementById("btn-tournaments-create").addEventListener("click", openCreateTournamentModal);
    document.getElementById("qa-new-tournament").addEventListener("click", openCreateTournamentModal);
    document.getElementById("qa-register-participant").addEventListener("click", () => loadView("participants"));
    document.getElementById("qa-open-oop").addEventListener("click", () => loadView("architecture"));
    document.getElementById("btn-refresh-architecture").addEventListener("click", renderArchitectureView);

    // Event delegation for dynamic card & button clicks
    document.querySelector(".main-content").addEventListener("click", async (e) => {
        const btn = e.target.closest("[data-action]");
        if (!btn) return;
        const action = btn.dataset.action;
        const id = btn.dataset.id;

        try {
            if (action === "open-tournament") {
                state.selectedTournamentId = id;
                await loadView("tournaments");
            } else if (action === "back-to-tournaments") {
                state.selectedTournamentId = null;
                await renderTournamentsView();
            } else if (action === "archive-tournament") {
                await api.updateTournamentStatus(id, "ARCHIVED");
                showToast("Tournament archived.", "success");
                await refreshCurrentView();
            } else if (action === "delete-tournament") {
                await api.deleteTournament(id);
                if (state.selectedTournamentId === id) state.selectedTournamentId = null;
                showToast("Tournament deleted.", "success");
                await refreshCurrentView();
            } else if (action === "generate-schedule") {
                const created = await api.generateSchedule(id);
                showToast(`Generated ${created.length} match(es) polymorphically!`, "success");
                await renderTournamentDetail(id);
            } else if (action === "export-tournament") {
                await openExportModal(id);
            } else if (action === "enroll-selected") {
                const select = document.getElementById("enroll-participant-select");
                if (!select || !select.value) {
                    showToast("Please select a participant to enroll.", "error");
                    return;
                }
                await api.enrollParticipant(id, select.value);
                showToast("Participant enrolled successfully!", "success");
                await renderTournamentDetail(id);
            } else if (action === "switch-detail-tab") {
                state.detailTab = btn.dataset.tab;
                await renderTournamentDetail(state.selectedTournamentId);
            } else if (action === "delete-participant") {
                await api.deleteParticipant(id);
                showToast("Participant removed.", "success");
                await renderParticipantsView();
            } else if (action === "record-match") {
                const match = state.matchesCache.find(m => m.id === id);
                if (match) {
                    openRecordResultModal(match);
                }
            }
        } catch (err) {
            showToast(err.message, "error");
        }
    });
}

function bindParticipantForm() {
    const soloBtn = document.getElementById("type-btn-solo");
    const squadBtn = document.getElementById("type-btn-squad");
    const soloFields = document.getElementById("solo-fields");
    const squadFields = document.getElementById("squad-fields");

    const toggleType = (type) => {
        state.participantFormType = type;
        soloBtn.classList.toggle("active", type === "SOLO");
        squadBtn.classList.toggle("active", type === "SQUAD");
        soloFields.classList.toggle("hidden", type !== "SOLO");
        squadFields.classList.toggle("hidden", type !== "SQUAD");

        document.getElementById("p-gamer-tag").required = type === "SOLO";
        document.getElementById("p-student-id").required = type === "SOLO";
        document.getElementById("p-team-tag").required = type === "SQUAD";
        document.getElementById("p-captain-name").required = type === "SQUAD";
        document.getElementById("p-member-names").required = type === "SQUAD";
    };

    soloBtn.addEventListener("click", () => toggleType("SOLO"));
    squadBtn.addEventListener("click", () => toggleType("SQUAD"));

    document.getElementById("participant-form").addEventListener("submit", async (e) => {
        e.preventDefault();
        try {
            const common = {
                name: document.getElementById("p-name").value.trim(),
                contactEmail: document.getElementById("p-email").value.trim(),
                department: document.getElementById("p-department").value.trim()
            };

            let payload;
            if (state.participantFormType === "SOLO") {
                payload = {
                    type: "SOLO",
                    ...common,
                    gamerTag: document.getElementById("p-gamer-tag").value.trim(),
                    studentId: document.getElementById("p-student-id").value.trim(),
                    rankTier: document.getElementById("p-rank-tier").value
                };
            } else {
                const members = document.getElementById("p-member-names").value
                    .split(/[,\n]+/)
                    .map(s => s.trim())
                    .filter(Boolean);
                payload = {
                    type: "SQUAD",
                    ...common,
                    teamTag: document.getElementById("p-team-tag").value.trim(),
                    captainName: document.getElementById("p-captain-name").value.trim(),
                    maxSize: Number(document.getElementById("p-max-size").value),
                    memberNames: members
                };
            }

            const created = await api.registerParticipant(payload);
            showToast(`Registered ${created.type}: ${created.name}`, "success");
            e.target.reset();
            toggleType(state.participantFormType);
            await renderParticipantsView();
        } catch (err) {
            showToast(err.message, "error");
        }
    });

    document.querySelectorAll("[data-pfilter]").forEach(btn => {
        btn.addEventListener("click", () => {
            state.participantFilterType = btn.dataset.pfilter;
            document.querySelectorAll("[data-pfilter]").forEach(b => b.classList.toggle("active", b === btn));
            renderParticipantsView();
        });
    });
}

function bindFilters() {
    document.getElementById("filter-tournament-format").addEventListener("change", renderTournamentsView);
    document.getElementById("filter-tournament-status").addEventListener("change", renderTournamentsView);
    document.getElementById("btn-reset-tournament-filters").addEventListener("click", () => {
        document.getElementById("filter-tournament-format").value = "";
        document.getElementById("filter-tournament-status").value = "";
        renderTournamentsView();
    });

    document.getElementById("filter-match-tournament").addEventListener("change", renderMatchesView);
    document.getElementById("filter-match-status").addEventListener("change", renderMatchesView);
    document.getElementById("btn-reset-match-filters").addEventListener("click", () => {
        document.getElementById("filter-match-tournament").value = "";
        document.getElementById("filter-match-status").value = "";
        renderMatchesView();
    });
}

async function loadView(viewName) {
    state.activeView = viewName;
    document.querySelectorAll(".nav-tab").forEach(btn => {
        btn.classList.toggle("active", btn.dataset.view === viewName);
    });
    document.querySelectorAll(".view").forEach(section => {
        section.classList.toggle("active", section.id === `view-${viewName}`);
    });
    await refreshCurrentView();
}

async function refreshCurrentView() {
    if (state.activeView === "dashboard") await renderDashboardView();
    else if (state.activeView === "tournaments") await renderTournamentsView();
    else if (state.activeView === "participants") await renderParticipantsView();
    else if (state.activeView === "matches") await renderMatchesView();
    else if (state.activeView === "architecture") await renderArchitectureView();
}

async function renderDashboardView() {
    const [summary, tournaments, matches] = await Promise.all([
        api.getDashboard(),
        api.listTournaments(),
        api.listMatches()
    ]);
    state.tournamentsCache = tournaments;
    state.matchesCache = matches;

    document.getElementById("kpi-grid").innerHTML = `
        <div class="kpi-card">
            <div class="kpi-label">Active Tournaments</div>
            <div class="kpi-value">${summary.activeTournaments}</div>
            <div class="kpi-sub">${summary.totalTournaments} total hosted</div>
        </div>
        <div class="kpi-card">
            <div class="kpi-label">Registered Competitors</div>
            <div class="kpi-value">${summary.totalParticipants}</div>
            <div class="kpi-sub">${summary.soloPlayers} Solo &middot; ${summary.squads} Squads</div>
        </div>
        <div class="kpi-card">
            <div class="kpi-label">Matches Completed</div>
            <div class="kpi-value">${summary.completedMatches}</div>
            <div class="kpi-sub">${summary.totalMatches} total scheduled</div>
        </div>
        <div class="kpi-card">
            <div class="kpi-label">Total Prize Pool</div>
            <div class="kpi-value">${formatMoney(summary.totalPrizePool)}</div>
            <div class="kpi-sub">Across active campus events</div>
        </div>
    `;

    const activeList = tournaments.filter(t => t.status !== "ARCHIVED").slice(0, 4);
    document.getElementById("dashboard-tournaments").innerHTML = activeList.length
        ? activeList.map(t => renderTournamentCard(t, true)).join("")
        : `<div class="empty-state">No active tournaments yet. Click "+ Create Tournament" to begin.</div>`;

    const prioritizedMatches = [
        ...matches.filter(m => m.status !== "COMPLETED"),
        ...matches.filter(m => m.status === "COMPLETED")
    ].slice(0, 4);
    document.getElementById("dashboard-matches").innerHTML = prioritizedMatches.length
        ? prioritizedMatches.map(renderMatchCard).join("")
        : `<div class="empty-state">No matches generated yet.</div>`;
}

async function renderTournamentsView() {
    if (state.selectedTournamentId) {
        await renderTournamentDetail(state.selectedTournamentId);
        return;
    }

    document.getElementById("tournaments-list-pane").classList.remove("hidden");
    document.getElementById("tournament-detail-pane").classList.add("hidden");

    const format = document.getElementById("filter-tournament-format").value;
    const status = document.getElementById("filter-tournament-status").value;
    const tournaments = await api.listTournaments(status, format);
    state.tournamentsCache = tournaments;

    document.getElementById("tournaments-grid").innerHTML = tournaments.length
        ? tournaments.map(t => renderTournamentCard(t, false)).join("")
        : `<div class="empty-state">No tournaments match the selected filters.</div>`;
}

async function renderTournamentDetail(tournamentId) {
    const [detail, allParticipants] = await Promise.all([
        api.getTournamentDetail(tournamentId),
        api.listParticipants()
    ]);

    const t = detail.tournament;
    state.matchesCache = detail.matches;

    document.getElementById("tournaments-list-pane").classList.add("hidden");
    const pane = document.getElementById("tournament-detail-pane");
    pane.classList.remove("hidden");

    const enrolledIds = new Set(t.participantIds);
    const availableParticipants = allParticipants.filter(p => !enrolledIds.has(p.id));
    const enrollOptions = availableParticipants.map(p =>
        `<option value="${escapeHtml(p.id)}">${escapeHtml(p.name)} (${escapeHtml(p.type)})</option>`
    ).join("");

    const anyCompleted = detail.matches.some(m => m.status === "COMPLETED");
    const generateLabel = detail.matches.length === 0 ? "Generate Schedule / Bracket" : "Regenerate Schedule";

    let tabContentHtml = "";
    if (state.detailTab === "matches") {
        tabContentHtml = detail.matches.length
            ? `<div class="card-grid">${detail.matches.map(renderMatchCard).join("")}</div>`
            : `<div class="empty-state">No matches generated yet. Enroll at least 2 competitors and click "Generate Schedule / Bracket".</div>`;
    } else if (state.detailTab === "standings") {
        tabContentHtml = `<div class="panel">${renderLeaderboardTable(detail.leaderboard, t.formatType)}</div>`;
    } else {
        tabContentHtml = detail.participants.length
            ? `<div class="card-grid">${detail.participants.map(p => renderParticipantCard(p, false)).join("")}</div>`
            : `<div class="empty-state">No participants enrolled yet.</div>`;
    }

    pane.innerHTML = `
        <div class="detail-hero">
            <div class="section-header" style="margin-bottom:0.8rem;">
                <div>
                    <button class="btn btn-ghost btn-sm" data-action="back-to-tournaments" type="button">&larr; Back to Tournaments</button>
                    <h2 style="margin-top:0.65rem;">${escapeHtml(t.title)}</h2>
                    <p class="muted">${escapeHtml(t.gameTitle)} &middot; <span class="mono">${escapeHtml(t.id)}</span></p>
                </div>
                <div style="display:flex; gap:0.5rem; flex-wrap:wrap; align-items:center;">
                    ${formatBadge(t.formatType)}
                    ${statusBadge(t.status)}
                    <button class="btn btn-primary btn-sm" data-action="generate-schedule" data-id="${escapeHtml(t.id)}" ${anyCompleted ? "disabled" : ""} type="button">
                        ${generateLabel}
                    </button>
                    <button class="btn btn-secondary btn-sm" data-action="export-tournament" data-id="${escapeHtml(t.id)}" type="button">
                        Export Report
                    </button>
                </div>
            </div>

            <div class="card-meta" style="margin-bottom:1rem;">
                <span>Capacity: <strong>${t.enrolledCount} / ${t.maxParticipants}</strong></span>
                <span>Matches: <strong>${t.matchCount}</strong></span>
                <span>Prize Pool: <strong>${formatMoney(t.prizePool)}</strong></span>
                <span>Entry Fee: <strong>${t.registrationFee > 0 ? formatMoney(t.registrationFee) : "Free"}</strong></span>
            </div>

            <div class="filter-bar" style="margin-bottom:0;">
                <label class="field" style="flex:1; min-width:240px;">
                    <span>Enroll Registered Competitor</span>
                    <select id="enroll-participant-select">
                        <option value="">-- Select a Solo Player or Squad --</option>
                        ${enrollOptions}
                    </select>
                </label>
                <button class="btn btn-primary" data-action="enroll-selected" data-id="${escapeHtml(t.id)}" type="button">
                    Enroll Competitor
                </button>
            </div>
        </div>

        <div class="detail-tabs">
            <button class="btn ${state.detailTab === "matches" ? "btn-primary" : "btn-ghost"}" data-action="switch-detail-tab" data-tab="matches" type="button">
                Bracket &amp; Matches (${detail.matches.length})
            </button>
            <button class="btn ${state.detailTab === "standings" ? "btn-primary" : "btn-ghost"}" data-action="switch-detail-tab" data-tab="standings" type="button">
                Live Leaderboard (${detail.leaderboard.length})
            </button>
            <button class="btn ${state.detailTab === "roster" ? "btn-primary" : "btn-ghost"}" data-action="switch-detail-tab" data-tab="roster" type="button">
                Enrolled Roster (${detail.participants.length})
            </button>
        </div>

        ${tabContentHtml}
    `;
}

async function renderParticipantsView() {
    const list = await api.listParticipants(state.participantFilterType);
    document.getElementById("participants-list").innerHTML = list.length
        ? list.map(p => renderParticipantCard(p, true)).join("")
        : `<div class="empty-state">No participants found for this filter.</div>`;
}

async function renderMatchesView() {
    const tSelect = document.getElementById("filter-match-tournament");
    const selectedTournament = tSelect.value;
    const status = document.getElementById("filter-match-status").value;

    const [tournaments, matches] = await Promise.all([
        api.listTournaments(),
        api.listMatches(selectedTournament, status)
    ]);

    tSelect.innerHTML = `<option value="">All Tournaments</option>` + tournaments.map(t =>
        `<option value="${escapeHtml(t.id)}" ${t.id === selectedTournament ? "selected" : ""}>${escapeHtml(t.title)}</option>`
    ).join("");

    state.matchesCache = matches;
    document.getElementById("matches-list").innerHTML = matches.length
        ? matches.map(renderMatchCard).join("")
        : `<div class="empty-state">No matches match the current filters.</div>`;
}

async function renderArchitectureView() {
    const metrics = await api.getArchitecture();
    document.getElementById("architecture-metrics").innerHTML = `
        <div class="kpi-card">
            <div class="kpi-label">Participant Subtypes</div>
            <div class="kpi-value">${metrics.soloPlayerCount + metrics.squadCount}</div>
            <div class="kpi-sub">SoloPlayer: ${metrics.soloPlayerCount} &middot; Squad: ${metrics.squadCount}</div>
        </div>
        <div class="kpi-card">
            <div class="kpi-label">KnockoutMatch Instances</div>
            <div class="kpi-value">${metrics.knockoutMatchCount}</div>
            <div class="kpi-sub">Single-elimination series</div>
        </div>
        <div class="kpi-card">
            <div class="kpi-label">LeagueMatch Instances</div>
            <div class="kpi-value">${metrics.leagueMatchCount}</div>
            <div class="kpi-sub">Round-robin fixtures (3/1/0 pts)</div>
        </div>
        <div class="kpi-card">
            <div class="kpi-label">BattleRoyaleMatch Instances</div>
            <div class="kpi-value">${metrics.battleRoyaleMatchCount}</div>
            <div class="kpi-sub">Multi-entrant placement + kills</div>
        </div>
    `;

    const formatRows = Object.entries(metrics.tournamentsByFormat || {})
        .map(([fmt, count]) => `<tr><td>${formatBadge(fmt)}</td><td><strong>${count}</strong></td></tr>`)
        .join("");

    document.getElementById("architecture-details").innerHTML = `
        <section class="panel">
            <div class="panel-header"><h3>Polymorphic Dispatch &amp; Factory Beans</h3></div>
            <div class="stack-list">
                <div class="entity-card">
                    <div class="card-title">StrategyFactory &rarr; ScoringStrategy</div>
                    <div class="chips">${metrics.activeStrategies.map(s => `<span class="chip mono">${escapeHtml(s)}</span>`).join("")}</div>
                </div>
                <div class="entity-card">
                    <div class="card-title">StrategyFactory &rarr; BracketGenerator</div>
                    <div class="chips">${metrics.activeGenerators.map(g => `<span class="chip mono">${escapeHtml(g)}</span>`).join("")}</div>
                </div>
                <div class="entity-card">
                    <div class="card-title">Tournaments by Format (${metrics.totalTournaments})</div>
                    <table><thead><tr><th>Format</th><th>Count</th></tr></thead><tbody>${formatRows}</tbody></table>
                </div>
            </div>
        </section>

        <section class="panel">
            <div class="panel-header"><h3>Java OOP Architecture Mapping</h3></div>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>OOP Concept</th><th>Implementation</th></tr></thead>
                    <tbody>
                        <tr><td>Abstraction</td><td class="mono">abstract Participant, abstract Match, ScoringStrategy, BracketGenerator, Exportable</td></tr>
                        <tr><td>Inheritance</td><td class="mono">SoloPlayer/Squad &rarr; Participant; Knockout/League/BattleRoyaleMatch &rarr; Match</td></tr>
                        <tr><td>Polymorphism</td><td class="mono">@JsonTypeInfo serialization, calculatePoints(), computeStandings(), generateSchedule()</td></tr>
                        <tr><td>Encapsulation</td><td class="mono">Private fields, defensive copying, Java record DTOs</td></tr>
                        <tr><td>Generics</td><td class="mono">Repository&lt;T, ID&gt; + AbstractJsonRepository&lt;T&gt; + JsonDataStore</td></tr>
                        <tr><td>Exception Handling</td><td class="mono">5 custom domain exceptions + @RestControllerAdvice GlobalExceptionHandler</td></tr>
                    </tbody>
                </table>
            </div>
        </section>
    `;
}

function openCreateTournamentModal() {
    openModal("Create New Tournament", `
        <form id="create-tournament-form" class="form-stack">
            <label class="field">
                <span>Tournament Title *</span>
                <input id="ct-title" type="text" required placeholder="e.g. Winter Valorant Clash">
            </label>
            <div class="form-grid">
                <label class="field">
                    <span>Game Title *</span>
                    <input id="ct-game" type="text" required placeholder="e.g. Valorant">
                </label>
                <label class="field">
                    <span>Format *</span>
                    <select id="ct-format" required>
                        <option value="KNOCKOUT">KNOCKOUT (Single Elimination)</option>
                        <option value="LEAGUE">LEAGUE (Round Robin)</option>
                        <option value="BATTLE_ROYALE">BATTLE_ROYALE (Lobby Survival)</option>
                    </select>
                </label>
            </div>
            <div class="form-grid">
                <label class="field">
                    <span>Max Participants (2-128) *</span>
                    <input id="ct-max" type="number" min="2" max="128" value="8" required>
                </label>
                <label class="field">
                    <span>Registration Fee ($)</span>
                    <input id="ct-fee" type="number" min="0" step="0.5" value="10" required>
                </label>
                <label class="field">
                    <span>Prize Pool ($)</span>
                    <input id="ct-prize" type="number" min="0" step="10" value="1000" required>
                </label>
            </div>
            <div class="form-actions">
                <button class="btn btn-ghost" id="ct-cancel" type="button">Cancel</button>
                <button class="btn btn-primary" type="submit">Create Tournament</button>
            </div>
        </form>
    `);

    document.getElementById("ct-cancel").addEventListener("click", closeModal);
    document.getElementById("create-tournament-form").addEventListener("submit", async (e) => {
        e.preventDefault();
        try {
            const created = await api.createTournament({
                title: document.getElementById("ct-title").value.trim(),
                gameTitle: document.getElementById("ct-game").value.trim(),
                formatType: document.getElementById("ct-format").value,
                maxParticipants: Number(document.getElementById("ct-max").value),
                registrationFee: Number(document.getElementById("ct-fee").value),
                prizePool: Number(document.getElementById("ct-prize").value)
            });
            closeModal();
            showToast(`Created tournament: ${created.title}`, "success");
            state.selectedTournamentId = created.id;
            await loadView("tournaments");
        } catch (err) {
            showToast(err.message, "error");
        }
    });
}

function openRecordResultModal(match) {
    if (match.matchType === "BATTLE_ROYALE") {
        const participantIds = Object.keys(match.placements || {});
        const count = participantIds.length;
        const rowsHtml = participantIds.map((pid, idx) => {
            const name = (match.participantNames || {})[pid] || pid;
            const currentRank = (match.placements[pid] && match.placements[pid] > 0) ? match.placements[pid] : (idx + 1);
            const currentKills = (match.kills || {})[pid] || 0;
            return `
                <tr>
                    <td><strong>${escapeHtml(name)}</strong></td>
                    <td><input type="number" class="br-rank-input" data-pid="${escapeHtml(pid)}" min="1" max="${count}" value="${currentRank}" required></td>
                    <td><input type="number" class="br-kills-input" data-pid="${escapeHtml(pid)}" min="0" value="${currentKills}" required></td>
                </tr>
            `;
        }).join("");

        openModal(`Record Battle Royale Lobby (${match.lobbyCode})`, `
            <form id="record-result-form" class="form-stack">
                <p class="muted">Assign unique finishing placements (1..${count}) and non-negative elimination counts.</p>
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>Competitor</th><th>Placement (1-${count})</th><th>Kills</th></tr></thead>
                        <tbody>${rowsHtml}</tbody>
                    </table>
                </div>
                <div class="form-actions">
                    <button class="btn btn-ghost" id="rr-cancel" type="button">Cancel</button>
                    <button class="btn btn-primary" type="submit">Submit Lobby Results</button>
                </div>
            </form>
        `);

        document.getElementById("rr-cancel").addEventListener("click", closeModal);
        document.getElementById("record-result-form").addEventListener("submit", async (e) => {
            e.preventDefault();
            try {
                const placements = {};
                const kills = {};
                document.querySelectorAll(".br-rank-input").forEach(input => {
                    placements[input.dataset.pid] = Number(input.value);
                });
                document.querySelectorAll(".br-kills-input").forEach(input => {
                    kills[input.dataset.pid] = Number(input.value);
                });
                await api.recordMatchResult(match.id, { placements, kills });
                closeModal();
                showToast("Battle Royale lobby results saved & leaderboard updated!", "success");
                await refreshCurrentView();
            } catch (err) {
                showToast(err.message, "error");
            }
        });
        return;
    }

    const hint = match.matchType === "KNOCKOUT"
        ? `Knockout Best of ${match.bestOf} — ties are not allowed.`
        : "League Fixture — Win = 3 pts, Draw = 1 pt, Loss = 0 pts.";

    openModal(`Record ${match.matchType} Match Score`, `
        <form id="record-result-form" class="form-stack">
            <p class="muted">${escapeHtml(hint)}</p>
            <div class="form-grid">
                <label class="field">
                    <span>${escapeHtml(match.participantAName)} Score *</span>
                    <input id="rr-score-a" type="number" min="0" value="${match.scoreA ?? 0}" required>
                </label>
                <label class="field">
                    <span>${escapeHtml(match.participantBName)} Score *</span>
                    <input id="rr-score-b" type="number" min="0" value="${match.scoreB ?? 0}" required>
                </label>
            </div>
            <div class="form-actions">
                <button class="btn btn-ghost" id="rr-cancel" type="button">Cancel</button>
                <button class="btn btn-primary" type="submit">Save Match Result</button>
            </div>
        </form>
    `);

    document.getElementById("rr-cancel").addEventListener("click", closeModal);
    document.getElementById("record-result-form").addEventListener("submit", async (e) => {
        e.preventDefault();
        try {
            await api.recordMatchResult(match.id, {
                scoreA: Number(document.getElementById("rr-score-a").value),
                scoreB: Number(document.getElementById("rr-score-b").value)
            });
            closeModal();
            showToast("Match score recorded & standings updated!", "success");
            await refreshCurrentView();
        } catch (err) {
            showToast(err.message, "error");
        }
    });
}

async function openExportModal(tournamentId) {
    const exported = await api.exportTournament(tournamentId);
    const jsonText = JSON.stringify(exported, null, 2);
    openModal("Export Tournament Report (Exportable)", `
        <div class="form-stack">
            <div>
                <h4 style="margin-bottom:0.4rem;">Formatted Summary</h4>
                <pre class="code-block">${escapeHtml(exported.summary)}</pre>
            </div>
            <div>
                <h4 style="margin-bottom:0.4rem;">Structured JSON</h4>
                <pre class="code-block">${escapeHtml(jsonText)}</pre>
            </div>
            <div class="form-actions">
                <button class="btn btn-primary" id="btn-download-json" type="button">Download JSON</button>
            </div>
        </div>
    `);
    document.getElementById("btn-download-json").addEventListener("click", () => {
        const blob = new Blob([jsonText], { type: "application/json" });
        const url = URL.createObjectURL(blob);
        const a = document.createElement("a");
        a.href = url;
        a.download = `${tournamentId}-export.json`;
        a.click();
        URL.revokeObjectURL(url);
    });
}

document.addEventListener("DOMContentLoaded", init);
