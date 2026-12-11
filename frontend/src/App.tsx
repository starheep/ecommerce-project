
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";

import Navbar from "./components/Navbar";
import Home from "./pages/Home";
import Login from "./pages/Login";
import Signup from "./pages/Signup";
import Products from "./pages/Products";
import Cart from "./pages/Cart";
import Checkout from "./pages/Checkout";
import Orders from "./pages/Orders";
import OrderDetails from "./pages/OrderDetails";
import AdminDashboard from "./pages/AdminDashboard";

import { AuthProvider, useAuth } from "./context/AuthContext";

function AdminRoute() {
    const { user, loading } = useAuth();

    if (loading) return <h2>Checking access...</h2>;
    if (!user) return <Navigate to="/login" replace />;
    if (!user.roles.includes("ROLE_ADMIN")) return <Navigate to="/" replace />;

    return <AdminDashboard />;
}

function OrdersRoute() {
    const { user, loading } = useAuth();

    if (loading) return <h2>Loading your account...</h2>;
    if (!user) return <Navigate to="/login" replace />;

    return <Orders />;
}

function OrderDetailsRoute() {
    const { user, loading } = useAuth();

    if (loading) return <h2>Loading your account...</h2>;
    if (!user) return <Navigate to="/login" replace />;

    return <OrderDetails />;
}

function App() {
    return (
        <AuthProvider>
            <BrowserRouter>
                <Navbar />

                <Routes>
                    <Route path="/" element={<Home />} />
                    <Route path="/products" element={<Products />} />
                    <Route path="/login" element={<Login />} />
                    <Route path="/signup" element={<Signup />} />
                    <Route path="/cart" element={<Cart />} />
                    <Route path="/checkout" element={<Checkout />} />
                    <Route path="/orders" element={<OrdersRoute />} />
                    <Route
                        path="/orders/:orderId"
                        element={<OrderDetailsRoute />}
                    />
                    <Route path="/admin" element={<AdminRoute />} />
                </Routes>
            </BrowserRouter>
        </AuthProvider>
    );
}

export default App;
