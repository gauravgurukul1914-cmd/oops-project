export function escapeHtml(value) {
    if (value === null || value === undefined) return "";
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#39;");
}

export function formatMoney(amount) {
    return `$${Number(amount || 0).toLocaleString("en-US", {
        minimumFractionDigits: 0,
        maximumFractionDigits: 2
    })}`;
}

export function formatBadge(format) {
    switch (format) {
        case "KNOCKOUT":
            return '<span class="badge badge-cyan">Knockout</span>';
        case "LEAGUE":
            return '<span class="badge badge-violet">League</span>';
        case "BATTLE_ROYALE":
            return '<span class="badge badge-amber">Battle Royale</span>';
        default:
            return `<span class="badge badge-slate">${escapeHtml(format)}</span>`;
    }
}

export function statusBadge(status) {
    switch (status) {
        case "REGISTRATION_OPEN":
            return '<span class="badge badge-emerald">Registration Open</span>';
        case "IN_PROGRESS":
            return '<span class="badge badge-cyan">In Progress</span>';
        case "COMPLETED":
            return '<span class="badge badge-violet">Completed</span>';
        case "UPCOMING":
            return '<span class="badge badge-amber">Upcoming</span>';
        case "ARCHIVED":
            return '<span class="badge badge-slate">Archived</span>';
        case "SCHEDULED":
            return '<span class="badge badge-amber">Scheduled</span>';
        default:
            return `<span class="badge badge-slate">${escapeHtml(status)}</span>`;
    }
}

export function showToast(message, type = "info") {
    const container = document.getElementById("toast-container");
    const toast = document.createElement("div");
    toast.className = `toast ${type}`;
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => {
        toast.remove();
    }, 3800);
}

export function openModal(title, bodyHtml) {
    document.getElementById("modal-title").textContent = title;
    document.getElementById("modal-body").innerHTML = bodyHtml;
    document.getElementById("modal-backdrop").classList.remove("hidden");
}

export function closeModal() {
    document.getElementById("modal-backdrop").classList.add("hidden");
    document.getElementById("modal-body").innerHTML = "";
}

export function renderTournamentCard(t, compact = false) {
    const fillPct = Math.min(100, Math.round((t.enrolledCount / Math.max(1, t.maxParticipants)) * 100));
    const archiveDisabled = t.status === "ARCHIVED" ? "disabled" : "";
    return `
        <article class="entity-card" data-tournament-id="${escapeHtml(t.id)}">
            <div class="card-top">
                <div>
                    <div class="card-title">${escapeHtml(t.title)}</div>
                    <div class="muted">${escapeHtml(t.gameTitle)} &middot; <span class="mono">${escapeHtml(t.id)}</span></div>
                </div>
                <div style="display:flex; gap:0.35rem; flex-wrap:wrap; justify-content:flex-end;">
                    ${formatBadge(t.formatType)}
                    ${statusBadge(t.status)}
                </div>
            </div>

            <div class="card-meta">
                <span>Slots: <strong>${t.enrolledCount}/${t.maxParticipants}</strong></span>
                <span>Matches: <strong>${t.matchCount}</strong></span>
                <span>Prize: <strong>${formatMoney(t.prizePool)}</strong></span>
                <span>Entry: <strong>${t.registrationFee > 0 ? formatMoney(t.registrationFee) : "Free"}</strong></span>
            </div>

            <div class="progress-track" aria-hidden="true">
                <div class="progress-fill" style="width:${fillPct}%"></div>
            </div>

            <div class="card-actions">
                <button class="btn btn-primary btn-sm" data-action="open-tournament" data-id="${escapeHtml(t.id)}" type="button">
                    Open Arena
                </button>
                ${!compact ? `
                <button class="btn btn-ghost btn-sm" data-action="archive-tournament" data-id="${escapeHtml(t.id)}" ${archiveDisabled} type="button">
                    Archive
                </button>
                <button class="btn btn-danger btn-sm" data-action="delete-tournament" data-id="${escapeHtml(t.id)}" type="button">
                    Delete
                </button>
                ` : ""}
            </div>
        </article>
    `;
}

export function renderParticipantCard(p, showDelete = true) {
    const typeBadge = p.type === "SQUAD"
        ? '<span class="badge badge-violet">SQUAD</span>'
        : '<span class="badge badge-cyan">SOLO</span>';

    const specificMeta = p.type === "SQUAD"
        ? `
            <span>Tag: <strong class="mono">[${escapeHtml(p.teamTag)}]</strong></span>
            <span>Captain: <strong>${escapeHtml(p.captainName)}</strong></span>
            <span>Roster: <strong>${p.rosterSize}/${p.maxSize}</strong></span>
          `
        : `
            <span>Handle: <strong class="mono">@${escapeHtml(p.gamerTag)}</strong></span>
            <span>ID: <strong class="mono">${escapeHtml(p.studentId)}</strong></span>
            <span>Rank: <strong>${escapeHtml(p.rankTier)}</strong></span>
          `;

    const memberChips = p.type === "SQUAD" && p.memberNames?.length
        ? `<div class="chips">${p.memberNames.map(m => `<span class="chip">${escapeHtml(m)}</span>`).join("")}</div>`
        : "";

    return `
        <article class="entity-card">
            <div class="card-top">
                <div>
                    <div class="card-title">${escapeHtml(p.name)}</div>
                    <div class="muted">${escapeHtml(p.department)} &middot; ${escapeHtml(p.contactEmail)}</div>
                </div>
                ${typeBadge}
            </div>
            <div class="card-meta">${specificMeta}</div>
            ${memberChips}
            ${showDelete ? `
            <div class="card-actions">
                <button class="btn btn-danger btn-sm" data-action="delete-participant" data-id="${escapeHtml(p.id)}" type="button">
                    Remove
                </button>
            </div>` : ""}
        </article>
    `;
}

export function renderMatchCard(m) {
    const timeText = new Date(m.scheduledTime).toLocaleString([], {
        month: "short", day: "numeric", hour: "2-digit", minute: "2-digit"
    });

    let bodyHtml = "";
    if (m.matchType === "BATTLE_ROYALE") {
        const entries = Object.keys(m.placements || {});
        const rows = entries
            .sort((a, b) => {
                const rankA = m.placements[a] || 999;
                const rankB = m.placements[b] || 999;
                return rankA - rankB;
            })
            .map(pid => {
                const rank = m.placements[pid];
                const kills = (m.kills || {})[pid] || 0;
                const name = (m.participantNames || {})[pid] || pid;
                return `<tr>
                    <td>${rank > 0 ? "#" + rank : "-"}</td>
                    <td>${escapeHtml(name)}</td>
                    <td>${kills}</td>
                </tr>`;
            }).join("");

        bodyHtml = `
            <div class="card-meta">
                <span>Lobby: <strong class="mono">${escapeHtml(m.lobbyCode)}</strong></span>
                <span>Entrants: <strong>${entries.length}</strong></span>
            </div>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Rank</th><th>Competitor</th><th>Kills</th></tr></thead>
                    <tbody>${rows}</tbody>
                </table>
            </div>
        `;
    } else {
        const isDone = m.status === "COMPLETED";
        const scoreText = isDone ? `${m.scoreA} : ${m.scoreB}` : "VS";
        const extra = m.matchType === "KNOCKOUT"
            ? `Best of ${m.bestOf}`
            : (m.drawAllowed ? "Draw Allowed" : "No Draws");
        bodyHtml = `
            <div class="match-scoreboard">
                <strong>${escapeHtml(m.participantAName)}</strong>
                <span class="score-pill">${scoreText}</span>
                <strong>${escapeHtml(m.participantBName)}</strong>
            </div>
            <div class="card-meta">
                <span>${escapeHtml(extra)}</span>
                ${m.winnerName ? `<span>Winner: <strong style="color:var(--emerald)">${escapeHtml(m.winnerName)}</strong></span>` : (isDone ? `<span>Result: <strong>Draw</strong></span>` : "")}
            </div>
        `;
    }

    const actionLabel = m.status === "COMPLETED" ? "Update Score" : "Record Result";
    return `
        <article class="entity-card">
            <div class="card-top">
                <div>
                    <div class="card-title">${escapeHtml(m.tournamentTitle)}</div>
                    <div class="muted">Round ${m.roundNumber} &middot; ${timeText} &middot; <span class="mono">${escapeHtml(m.id)}</span></div>
                </div>
                <div style="display:flex; gap:0.35rem; flex-wrap:wrap;">
                    ${formatBadge(m.matchType)}
                    ${statusBadge(m.status)}
                </div>
            </div>
            ${bodyHtml}
            <div class="card-actions">
                <button class="btn btn-primary btn-sm" data-action="record-match" data-id="${escapeHtml(m.id)}" type="button">
                    ${actionLabel}
                </button>
            </div>
        </article>
    `;
}

export function renderLeaderboardTable(entries, formatType) {
    if (!entries || !entries.length) {
        return `<div class="empty-state">No enrolled competitors yet to compute standings.</div>`;
    }
    const isBR = formatType === "BATTLE_ROYALE";
    const rows = entries.map(row => `
        <tr class="rank-${row.rank}">
            <td>#${row.rank}</td>
            <td>
                <strong>${escapeHtml(row.participantName)}</strong>
                <span class="mono muted">${escapeHtml(row.tagOrHandle)}</span>
            </td>
            <td><span class="badge ${row.participantType === "SQUAD" ? "badge-violet" : "badge-cyan"}">${escapeHtml(row.participantType)}</span></td>
            <td><strong>${row.points}</strong></td>
            <td>${row.played}</td>
            <td>${row.wins}</td>
            ${!isBR ? `<td>${row.draws}</td><td>${row.losses}</td><td>${row.scoreDiff >= 0 ? "+" + row.scoreDiff : row.scoreDiff}</td>` : `<td>${row.totalKills}</td>`}
        </tr>
    `).join("");

    return `
        <div class="table-wrap">
            <table>
                <thead>
                    <tr>
                        <th>Rank</th>
                        <th>Competitor</th>
                        <th>Type</th>
                        <th>Points</th>
                        <th>Played</th>
                        <th>${isBR ? "1st Finishes" : "Wins"}</th>
                        ${!isBR ? `<th>Draws</th><th>Losses</th><th>Diff</th>` : `<th>Total Kills</th>`}
                    </tr>
                </thead>
                <tbody>${rows}</tbody>
            </table>
        </div>
    `;
}
