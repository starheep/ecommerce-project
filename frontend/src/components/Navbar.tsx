
import { useEffect, useState } from "react";
import { Link, NavLink, useLocation } from "react-router-dom";
import {
    Search,
    ShoppingBag,
    UserRound,
    Heart,
    Menu,
    ClipboardList,
} from "lucide-react";

import api from "../services/api";
import { useAuth } from "../context/AuthContext";
import "./Navbar.css";

interface CartData {
    cartId: number;
    totalPrice: number;
    products: {
        productId: number;
        quantity: number;
    }[];
}

function Navbar() {
    const [cartCount, setCartCount] = useState(0);
    const location = useLocation();
    const { user } = useAuth();

    useEffect(() => {
        let isMounted = true;

        const fetchCartCount = async () => {
            if (!user) {
                setCartCount(0);
                return;
            }

            try {
                const response = await api.get<CartData>(
                    "/carts/user/cart"
                );

                if (isMounted) {
                    const totalItems = (response.data.products ?? []).reduce(
                        (total, product) => total + product.quantity,
                        0
                    );

                    setCartCount(totalItems);
                }
            } catch (error) {
                console.error("Unable to fetch cart count:", error);

                if (isMounted) {
                    setCartCount(0);
                }
            }
        };

        fetchCartCount();

        window.addEventListener("focus", fetchCartCount);

        return () => {
            isMounted = false;
            window.removeEventListener("focus", fetchCartCount);
        };
    }, [user, location.pathname]);

    return (
        <header className="navbar">
            <div className="navbar-container">
                <Link to="/" className="navbar-logo">
                    <span className="logo-mark">S</span>
                    <span>SHOPORA</span>
                </Link>

                <nav className="navbar-links">
                    <NavLink to="/" end>Home</NavLink>
                    <NavLink to="/products">Shop</NavLink>
                    <a href="#categories">Categories</a>
                    <a href="#about">About</a>
                </nav>

                <div className="navbar-actions">
                    <button className="icon-button" aria-label="Search">
                        <Search size={20} />
                    </button>

                    <button className="icon-button" aria-label="Wishlist">
                        <Heart size={20} />
                    </button>

                    {user && (
                        <Link
                            to="/orders"
                            className="icon-button"
                            aria-label="My Orders"
                            title="My Orders"
                        >
                            <ClipboardList size={20} />
                        </Link>
                    )}

                    <Link
                        to={user ? "/" : "/login"}
                        className="icon-button"
                        aria-label="Account"
                    >
                        <UserRound size={20} />
                    </Link>

                    <Link
                        to="/cart"
                        className="icon-button cart-button"
                        aria-label={`Shopping cart, ${cartCount} items`}
                    >
                        <ShoppingBag size={20} />

                        <span className="cart-count">
                            {cartCount}
                        </span>
                    </Link>
                </div>

                <button className="mobile-menu" aria-label="Open menu">
                    <Menu size={23} />
                </button>
            </div>
        </header>
    );
}

export default Navbar;
