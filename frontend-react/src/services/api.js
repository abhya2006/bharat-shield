import axios from "axios";

const API_BASE = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";
const PROFILE_KEY = "bharatshield.profile";
const SESSION_VERSION_KEY = "bharatshield.sessionVersion";
const SESSION_VERSION = "2026-04-28-session-auth-v1";

export const api = axios.create({
  baseURL: API_BASE,
  withCredentials: true,
  headers: {
    "Content-Type": "application/json",
  },
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      clearSession();
      throw new Error("Session expired. Please login again.");
    }
    throw error;
  },
);

export function migrateSession() {
  if (localStorage.getItem(SESSION_VERSION_KEY) !== SESSION_VERSION) {
    clearSession();
    localStorage.setItem(SESSION_VERSION_KEY, SESSION_VERSION);
  }
}

export function saveProfile(profile) {
  localStorage.setItem(PROFILE_KEY, JSON.stringify(profile));
}

export function readProfile() {
  try {
    return JSON.parse(localStorage.getItem(PROFILE_KEY) || "null");
  } catch {
    return null;
  }
}

export function clearSession() {
  localStorage.removeItem(PROFILE_KEY);
}

export const clearToken = clearSession;

export function hasSession() {
  return Boolean(readProfile());
}

async function request(path, options = {}) {
  const profile = readProfile();
  if (!profile) {
    throw new Error("Session expired. Please login again.");
  }

  try {
    const response = await api.request({
      url: path,
      ...options,
      headers: {
        ...(profile.bankId ? { "X-Bank-Id": profile.bankId } : {}),
        ...(options.headers || {}),
      },
    });
    return response.data;
  } catch (error) {
    if (error.message) {
      throw error;
    }
    throw new Error(`Request failed: ${error.response?.status || "Backend is not reachable"}`);
  }
}

export async function login(username, password) {
  try {
    const response = await api.post("/auth/login", { username, password });
    saveProfile(response.data);
    return response.data;
  } catch (error) {
    if (error.message === "Session expired. Please login again.") {
      throw new Error("Invalid credentials");
    }
    throw new Error("Invalid credentials");
  }
}

export async function logout() {
  try {
    await api.post("/auth/logout");
  } finally {
    clearSession();
  }
}

export function fetchSummary() {
  return request("/api/dashboard/summary");
}

export function scoreTransaction(payload) {
  const profile = readProfile();
  const bankId = payload.bankId || (profile?.bankId && profile.bankId !== "BHARATSHIELD" ? profile.bankId : "BHARATSHIELD");
  return request("/api/transactions/score", {
    method: "POST",
    headers: { "X-Bank-Id": bankId, "X-Idempotency-Key": payload.requestId || `${bankId}-${Date.now()}` },
    data: payload,
  });
}

export function checkScam(payload) {
  return request("/api/humo-bot/check", {
    method: "POST",
    data: payload,
  });
}

export function federatedUpdate(payload) {
  return request("/api/federated/update", {
    method: "POST",
    data: payload,
  });
}

export function fetchCentralRegistry() {
  return request("/api/central/registry");
}
