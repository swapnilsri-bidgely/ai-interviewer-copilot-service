/**
 * API Client — handles all REST calls to the Spring Boot backend.
 * JWT token is stored in localStorage after login.
 */
const API_BASE = '/api/v1';

const Api = {

    getToken() {
        return localStorage.getItem('jwt_token');
    },

    setToken(token) {
        localStorage.setItem('jwt_token', token);
    },

    setUser(user) {
        localStorage.setItem('user', JSON.stringify(user));
    },

    getUser() {
        const u = localStorage.getItem('user');
        return u ? JSON.parse(u) : null;
    },

    clearAuth() {
        localStorage.removeItem('jwt_token');
        localStorage.removeItem('user');
    },

    isLoggedIn() {
        return !!this.getToken();
    },

    headers(isJson) {
        const h = {};
        const token = this.getToken();
        if (token) h['Authorization'] = 'Bearer ' + token;
        if (isJson) h['Content-Type'] = 'application/json';
        return h;
    },

    async request(method, path, body, isFormData) {
        const opts = { method, headers: this.headers(!isFormData) };
        if (body) {
            opts.body = isFormData ? body : JSON.stringify(body);
        }
        const resp = await fetch(API_BASE + path, opts);
        if (resp.status === 401) {
            this.clearAuth();
            window.location.href = '/login';
            throw new Error('Unauthorized');
        }
        if (!resp.ok) {
            const err = await resp.json().catch(() => ({ message: 'Request failed' }));
            throw new Error(err.message || 'Request failed');
        }
        if (resp.status === 204) return null;
        return resp.json();
    },

    // ── Auth ─────────────────────────────────────────────────────────
    signup(data)  { return this.request('POST', '/auth/signup', data); },
    login(data)   { return this.request('POST', '/auth/login', data); },

    // ── Dashboard ────────────────────────────────────────────────────
    dashboard()   { return this.request('GET', '/dashboard'); },

    // ── Jobs ─────────────────────────────────────────────────────────
    getJobs()          { return this.request('GET', '/jobs'); },
    getJob(id)         { return this.request('GET', '/jobs/' + id); },
    createJob(data)    { return this.request('POST', '/jobs', data); },
    updateJob(id, data){ return this.request('PUT', '/jobs/' + id, data); },
    deleteJob(id)      { return this.request('DELETE', '/jobs/' + id); },

    uploadJobFile(formData) {
        return this.request('POST', '/jobs/upload', formData, true);
    },

    // ── Candidates ───────────────────────────────────────────────────
    getCandidate(id)          { return this.request('GET', '/candidates/' + id); },
    getCandidateAnalysis(id)  { return this.request('GET', '/candidates/' + id + '/analysis'); },

    getCandidatesForJob(jobId) {
        return this.request('GET', '/jobs/' + jobId + '/candidates');
    },

    getTopMatches(jobId, limit) {
        return this.request('GET', '/jobs/' + jobId + '/top-matches?limit=' + (limit || 10));
    },

    uploadResume(jobId, formData) {
        return this.request('POST', '/jobs/' + jobId + '/candidates/upload-resume', formData, true);
    },

    // ── Interviews ───────────────────────────────────────────────────
    analyzeInterview(formData) {
        return this.request('POST', '/interviews/analyze', formData, true);
    },
    getInterviewFeedback(id) {
        return this.request('GET', '/interviews/' + id);
    },
    getInterviewsByJob(jobId) {
        return this.request('GET', '/interviews/job/' + jobId);
    },
    getInterviewsByCandidate(candidateId) {
        return this.request('GET', '/interviews/candidate/' + candidateId);
    },
    getInterviewsByJobAndCandidate(jobId, candidateId) {
        return this.request('GET', '/interviews/job/' + jobId + '/candidate/' + candidateId);
    },
    getInterviewerReport(interviewerName) {
        return this.request('GET', '/interviews/interviewer/' + encodeURIComponent(interviewerName) + '/report');
    },

    // ── Interviewers ────────────────────────────────────────────────
    getInterviewers() {
        return this.request('GET', '/interviewers');
    },
    getInterviewer(id) {
        return this.request('GET', '/interviewers/' + id);
    },
    createInterviewer(data) {
        return this.request('POST', '/interviewers', data);
    },
    updateInterviewer(id, data) {
        return this.request('PUT', '/interviewers/' + id, data);
    },
    deleteInterviewer(id) {
        return this.request('DELETE', '/interviewers/' + id);
    },
    toggleInterviewerActive(id) {
        return this.request('PATCH', '/interviewers/' + id + '/toggle-active');
    }
};
