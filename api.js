const BASE = import.meta.env.VITE_API_URL ?? "http://localhost:8080";

export async function api(path, { method = "GET", body } = {}) {
  const token = localStorage.getItem("token");
  const res = await fetch(BASE + path, {
    method,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
    },
    body: body ? JSON.stringify(body) : undefined,
  });
  if (res.status === 204) return null;
  const data = await res.json().catch(() => null);
  if (res.status === 401 && token && path !== "/api/auth/login") {
    localStorage.clear();
    window.location.reload();
  }
  if (!res.ok) throw new Error(data?.message ?? `Erro ${res.status}`);
  return data;
}
