import { createContext, ReactNode, useContext } from "react";
import { useQuery } from "@tanstack/react-query";
import { http } from "../api/http";

export interface User {
    name: string;
    email: string | null;
    groups: string[];
}

const UserContext = createContext<User | null>(null);
export const useUser = () => useContext(UserContext);

export function AuthProvider({ children }: { children: ReactNode }) {
    const { data, isLoading } = useQuery({
        queryKey: ["me"],
        // A 401 here triggers the redirect to the login (see http.ts)
        queryFn: async () => (await http.get<User>("/me")).data,
        retry: false,
        staleTime: Infinity,
    });

    if (isLoading) return <p>Loading…</p>;
    return <UserContext.Provider value={data ?? null}>{children}</UserContext.Provider>;
}

// Logout has to be a real form post: the browser must follow the redirect through the identity provider.
export function LogoutButton() {
    const raw = document.cookie.split("; ").find((c) => c.startsWith("XSRF-TOKEN="))?.split("=")[1] ?? "";
    return (
        <form method="post" action="/logout" style={{ display: "inline" }}>
            <input type="hidden" name="_csrf" value={decodeURIComponent(raw)} />
            <button type="submit">Log out</button>
        </form>
    );
}
