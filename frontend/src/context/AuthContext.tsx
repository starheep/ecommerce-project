
import {
    createContext,
    useContext,
    useEffect,
    useState,
    type ReactNode,
} from "react";

import api, { initializeCsrf } from "../services/api";

export interface AuthUser {
    id: number;
    username: string;
    jwtToken?: string;
    roles: string[];
}

interface SignupData {
    username: string;
    email: string;
    password: string;
}

interface LoginData {
    username: string;
    password: string;
}

interface AuthContextType {
    user: AuthUser | null;
    loading: boolean;
    isAuthenticated: boolean;
    signup: (data: SignupData) => Promise<void>;
    login: (data: LoginData) => Promise<void>;
    logout: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
    const [user, setUser] = useState<AuthUser | null>(null);
    const [loading, setLoading] = useState(true);

    // Restore the logged-in user when the application loads.
    useEffect(() => {
        const restoreSession = async () => {
            try {
                await initializeCsrf();

                const response = await api.get<AuthUser>("/auth/user");
                setUser(response.data);
            } catch {
                setUser(null);
            } finally {
                setLoading(false);
            }
        };

        restoreSession();
    }, []);

    // Register a new customer.
    const signup = async (data: SignupData): Promise<void> => {
        await initializeCsrf();

        await api.post("/auth/signup", data);
    };

    // Authenticate an existing customer.
    const login = async (data: LoginData): Promise<void> => {
        await initializeCsrf();

        const response = await api.post<AuthUser>("/auth/signin", data);

        setUser(response.data);
    };

    // Sign out and clear the authentication cookie.
    const logout = async (): Promise<void> => {
        try {
            await initializeCsrf();
            await api.post("/auth/signout");
        } finally {
            setUser(null);
        }
    };

    return (
        <AuthContext.Provider
            value={{
                user,
                loading,
                isAuthenticated: user !== null,
                signup,
                login,
                logout,
            }}
        >
            {children}
        </AuthContext.Provider>
    );
}

// Access authentication from any component.
export function useAuth(): AuthContextType {
    const context = useContext(AuthContext);

    if (!context) {
        throw new Error("useAuth must be used inside AuthProvider");
    }

    return context;
}
