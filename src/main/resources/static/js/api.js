const BASE = "/api";

async function request(path, options = {}) {
    const config = {
        headers: { "Content-Type": "application/json", ...(options.headers || {}) },
        ...options
    };
    const response = await fetch(`${BASE}${path}`, config);
    if (response.status === 204) {
        return null;
    }
    const text = await response.text();
    const data = text ? JSON.parse(text) : null;
    if (!response.ok) {
        const message = data && data.message ? data.message : `Request failed (${response.status})`;
        throw new Error(message);
    }
    return data;
}

export const api = {
    getDashboard: () => request("/dashboard"),
    getArchitecture: () => request("/architecture"),

    listTournaments: (status = "", format = "") => {
        const params = new URLSearchParams();
        if (status) params.set("status", status);
        if (format) params.set("format", format);
        const query = params.toString();
        return request(`/tournaments${query ? "?" + query : ""}`);
    },
    createTournament: (payload) => request("/tournaments", {
        method: "POST",
        body: JSON.stringify(payload)
    }),
    getTournamentDetail: (id) => request(`/tournaments/${encodeURIComponent(id)}`),
    updateTournamentStatus: (id, status) => request(`/tournaments/${encodeURIComponent(id)}/status`, {
        method: "PATCH",
        body: JSON.stringify({ status })
    }),
    deleteTournament: (id) => request(`/tournaments/${encodeURIComponent(id)}`, {
        method: "DELETE"
    }),
    enrollParticipant: (tournamentId, participantId) => request(
        `/tournaments/${encodeURIComponent(tournamentId)}/enroll`,
        {
            method: "POST",
            body: JSON.stringify({ participantId })
        }
    ),
    generateSchedule: (tournamentId) => request(
        `/tournaments/${encodeURIComponent(tournamentId)}/schedule`,
        { method: "POST" }
    ),
    exportTournament: (tournamentId) => request(`/tournaments/${encodeURIComponent(tournamentId)}/export`),

    listParticipants: (type = "") => request(`/participants${type ? "?type=" + encodeURIComponent(type) : ""}`),
    registerParticipant: (payload) => request("/participants", {
        method: "POST",
        body: JSON.stringify(payload)
    }),
    deleteParticipant: (id) => request(`/participants/${encodeURIComponent(id)}`, {
        method: "DELETE"
    }),

    listMatches: (tournamentId = "", status = "") => {
        const params = new URLSearchParams();
        if (tournamentId) params.set("tournamentId", tournamentId);
        if (status) params.set("status", status);
        const query = params.toString();
        return request(`/matches${query ? "?" + query : ""}`);
    },
    recordMatchResult: (matchId, payload) => request(
        `/matches/${encodeURIComponent(matchId)}/result`,
        {
            method: "POST",
            body: JSON.stringify(payload)
        }
    )
};
