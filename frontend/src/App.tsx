import { LogoutButton, useUser } from "./auth/AuthProvider";
import Orders from "./pages/Orders";
import Products from "./pages/Products";

export default function App() {
  const user = useUser();

  return (
    <main style={{ fontFamily: "sans-serif", maxWidth: 900, margin: "2rem auto" }}>
      <header style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
        <h1>Shop</h1>
        <div>
          {user?.name} {user?.groups.length ? `(${user.groups.join(", ")})` : ""} <LogoutButton />
        </div>
      </header>
      <Products />
      <Orders />
    </main>
  );
}
