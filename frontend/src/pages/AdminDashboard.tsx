
import { useState } from "react";
import {
    LayoutDashboard,
    Package,
    Tags,
    ShoppingBag,
    Users,
    Settings,
    LogOut,
    Menu,
    X,
    Plus,
    ArrowUpRight,
} from "lucide-react";

import { useAuth } from "../context/AuthContext";
import AdminProducts from "./AdminProducts";
import AdminCategories from "./AdminCategories";
import "./AdminDashboard.css";

function AdminDashboard() {
    const { user, logout } = useAuth();
    const [activeSection, setActiveSection] = useState("Overview");
    const [sidebarOpen, setSidebarOpen] = useState(false);

    const navigation = [
        { name: "Overview", icon: LayoutDashboard },
        { name: "Products", icon: Package },
        { name: "Categories", icon: Tags },
        { name: "Orders", icon: ShoppingBag },
        { name: "Customers", icon: Users },
        { name: "Settings", icon: Settings },
    ];

    const handleLogout = async () => {
        await logout();
        window.location.href = "/login";
    };

    return (
        <div className="admin-layout">
            {sidebarOpen && (
                <div
                    className="admin-overlay"
                    onClick={() => setSidebarOpen(false)}
                />
            )}

            <aside className={`admin-sidebar ${sidebarOpen ? "open" : ""}`}>
                <div className="admin-brand">
                    <span>SHOPORA</span>
                    <button
                        className="admin-close-sidebar"
                        onClick={() => setSidebarOpen(false)}
                    >
                        <X size={20} />
                    </button>
                </div>

                <div className="admin-sidebar-label">MANAGEMENT</div>

                <nav className="admin-navigation">
                    {navigation.map((item) => {
                        const Icon = item.icon;

                        return (
                            <button
                                key={item.name}
                                className={`admin-nav-item ${
                                    activeSection === item.name ? "active" : ""
                                }`}
                                onClick={() => {
                                    setActiveSection(item.name);
                                    setSidebarOpen(false);
                                }}
                            >
                                <Icon size={19} />
                                <span>{item.name}</span>
                            </button>
                        );
                    })}
                </nav>

                <div className="admin-sidebar-bottom">
                    <div className="admin-profile">
                        <div className="admin-avatar">A</div>
                        <div className="admin-profile-info">
                            <strong>{user?.username ?? "Administrator"}</strong>
                            <span>Administrator</span>
                        </div>
                    </div>

                    <button className="admin-logout" onClick={handleLogout}>
                        <LogOut size={18} />
                        <span>Logout</span>
                    </button>
                </div>
            </aside>

            <main className="admin-main">
                <header className="admin-topbar">
                    <button
                        className="admin-menu-button"
                        onClick={() => setSidebarOpen(true)}
                    >
                        <Menu size={22} />
                    </button>

                    <div>
                        <p className="admin-topbar-label">SHOPORA / ADMIN</p>
                        <h2>{activeSection}</h2>
                    </div>

                    <div className="admin-topbar-right">
                        <span className="admin-status-dot" />
                        <span>Admin Panel</span>
                    </div>
                </header>

                <div className="admin-content">
                    {activeSection === "Overview" && (
                        <>
                            <div className="admin-welcome">
                                <div>
                                    <p className="admin-eyebrow">STORE MANAGEMENT</p>
                                    <h1>Welcome back, {user?.username}.</h1>
                                    <p>Here's what's happening with your store.</p>
                                </div>

                                <button
                                    className="admin-primary-button"
                                    onClick={() => setActiveSection("Products")}
                                >
                                    <Plus size={18} />
                                    Manage Products
                                </button>
                            </div>

                            <div className="admin-stats-grid">
                                <div className="admin-stat-card">
                                    <div className="admin-stat-top">
                                        <span>Total Products</span>
                                        <Package size={20} />
                                    </div>
                                    <h2>—</h2>
                                    <p>Product inventory</p>
                                </div>

                                <div className="admin-stat-card">
                                    <div className="admin-stat-top">
                                        <span>Total Categories</span>
                                        <Tags size={20} />
                                    </div>
                                    <h2>—</h2>
                                    <p>Store categories</p>
                                </div>

                                <div className="admin-stat-card">
                                    <div className="admin-stat-top">
                                        <span>Total Orders</span>
                                        <ShoppingBag size={20} />
                                    </div>
                                    <h2>—</h2>
                                    <p>Customer orders</p>
                                </div>

                                <div className="admin-stat-card">
                                    <div className="admin-stat-top">
                                        <span>Total Customers</span>
                                        <Users size={20} />
                                    </div>
                                    <h2>—</h2>
                                    <p>Registered customers</p>
                                </div>
                            </div>

                            <section className="admin-quick-section">
                                <div className="admin-section-heading">
                                    <div>
                                        <h2>Quick Actions</h2>
                                        <p>Manage your store efficiently.</p>
                                    </div>
                                </div>

                                <div className="admin-quick-grid">
                                    <button
                                        className="admin-quick-card"
                                        onClick={() => setActiveSection("Products")}
                                    >
                                        <Package size={23} />
                                        <strong>Manage Products</strong>
                                        <span>Add, edit and remove products.</span>
                                        <ArrowUpRight size={18} />
                                    </button>

                                    <button
                                        className="admin-quick-card"
                                        onClick={() => setActiveSection("Categories")}
                                    >
                                        <Tags size={23} />
                                        <strong>Manage Categories</strong>
                                        <span>Organize your product categories.</span>
                                        <ArrowUpRight size={18} />
                                    </button>

                                    <button
                                        className="admin-quick-card"
                                        onClick={() => setActiveSection("Orders")}
                                    >
                                        <ShoppingBag size={23} />
                                        <strong>View Orders</strong>
                                        <span>Track customer orders.</span>
                                        <ArrowUpRight size={18} />
                                    </button>
                                </div>
                            </section>
                        </>
                    )}

                    {activeSection === "Products" && <AdminProducts />}

                    {activeSection === "Categories" && <AdminCategories />}

                    {activeSection !== "Overview" &&
                        activeSection !== "Products" &&
                        activeSection !== "Categories" && (
                            <section className="admin-placeholder">
                                <div className="admin-placeholder-icon">
                                    {(() => {
                                        const Icon =
                                            navigation.find(
                                                (item) => item.name === activeSection
                                            )?.icon ?? LayoutDashboard;

                                        return <Icon size={30} />;
                                    })()}
                                </div>

                                <h2>{activeSection}</h2>
                                <p>
                                    This section will be implemented in the next
                                    development steps.
                                </p>
                            </section>
                        )}
                </div>
            </main>
        </div>
    );
}

export default AdminDashboard;
