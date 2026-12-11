
import axios from "axios";

const API_BASE_URL =
    import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

const api = axios.create({
    baseURL: API_BASE_URL,
    withCredentials: true,
    headers: {
        "Content-Type": "application/json",
    },
});

let csrfToken: string | null = null;

export const initializeCsrf = async (): Promise<string> => {
    const response = await api.get<{ token: string }>("/auth/csrf");

    csrfToken = response.data.token;

    return csrfToken;
};

api.interceptors.request.use(async (config) => {
    const method = config.method?.toLowerCase();

    if (method && ["post", "put", "patch", "delete"].includes(method)) {
        const token = await initializeCsrf();

        config.headers.set("X-XSRF-TOKEN", token);
    }

    return config;
});

export default api;



