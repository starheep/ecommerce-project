import { useEffect, useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import axios from "axios";

import api from "../services/api";
import "./Cart.css";

const IMAGE_BASE_URL = "http://localhost:8080/images/";

interface Product {
    productId: number;
    productName: string;
    productDescription?: string;
    price: number;
    specialPrice: number;
    quantity: number;
    image?: string;
}

interface CartData {
    cartId: number;
    totalPrice: number;
    products: Product[];
}

function Cart() {
    const navigate = useNavigate();

    const [cart, setCart] = useState<CartData | null>(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [updatingProductId, setUpdatingProductId] = useState<number | null>(
        null
    );

    const formatPrice = (price: number) =>
        `₹${Number(price || 0).toLocaleString("en-IN", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2,
        })}`;

    const fetchCart = async () => {
        try {
            setLoading(true);
            setError("");

            const response = await api.get<CartData>("/carts/user/cart");
            setCart(response.data);
        } catch (err) {
            if (axios.isAxiosError(err)) {
                setError(
                    err.response?.data?.message ||
                    "Unable to load your cart. Please try again."
                );
            } else {
                setError("Something went wrong while loading your cart.");
            }
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchCart();
    }, []);

    const updateQuantity = async (
        productId: number,
        operation: "add" | "delete"
    ) => {
        try {
            setUpdatingProductId(productId);
            setError("");

            await api.put(
                `/cart/products/${productId}/quantity/${operation}`
            );

            await fetchCart();
        } catch (err) {
            if (axios.isAxiosError(err)) {
                setError(
                    err.response?.data?.message ||
                    "Unable to update product quantity."
                );
            } else {
                setError("Something went wrong while updating quantity.");
            }
        } finally {
            setUpdatingProductId(null);
        }
    };

    const removeProduct = async (productId: number) => {
        if (!cart) return;

        try {
            setUpdatingProductId(productId);
            setError("");

            await api.delete(
                `/carts/${cart.cartId}/product/${productId}`
            );

            await fetchCart();
        } catch (err) {
            if (axios.isAxiosError(err)) {
                setError(
                    err.response?.data?.message ||
                    "Unable to remove this product from your cart."
                );
            } else {
                setError("Something went wrong while removing the product.");
            }
        } finally {
            setUpdatingProductId(null);
        }
    };

    if (loading) {
        return (
            <div className="cart-page">
                <div className="cart-loading">
                    Loading your cart...
                </div>
            </div>
        );
    }

    if (error && !cart) {
        return (
            <div className="cart-page">
                <div className="cart-error">
                    {error}
                    <button onClick={fetchCart}>Try Again</button>
                </div>
            </div>
        );
    }

    if (!cart || cart.products.length === 0) {
        return (
            <div className="cart-page">
                <div className="cart-empty">
                    <div className="cart-empty-icon">🛒</div>

                    <h2>Your cart is empty</h2>

                    <p>
                        Looks like you haven't added anything to your cart yet.
                    </p>

                    <Link to="/products" className="cart-shop-button">
                        Continue Shopping
                    </Link>
                </div>
            </div>
        );
    }

    return (
        <div className="cart-page">
            <div className="cart-container">
                <div className="cart-header">
                    <div>
                        <p className="cart-eyebrow">SHOPORA</p>
                        <h1>Shopping Cart</h1>
                        <p>
                            {cart.products.length}{" "}
                            {cart.products.length === 1 ? "item" : "items"} in
                            your cart
                        </p>
                    </div>

                    <Link to="/products" className="cart-continue-link">
                        Continue Shopping
                    </Link>
                </div>

                {error && (
                    <div className="cart-error-message">
                        {error}
                    </div>
                )}

                <div className="cart-layout">
                    <div className="cart-items">
                        {cart.products.map((product) => (
                            <div
                                className="cart-item"
                                key={product.productId}
                            >
                                <div className="cart-item-image">
                                    {product.image ? (
                                        <img
                                            src={`${IMAGE_BASE_URL}${product.image}`}
                                            alt={product.productName}
                                        />
                                    ) : (
                                        <div className="cart-no-image">
                                            No Image
                                        </div>
                                    )}
                                </div>

                                <div className="cart-item-details">
                                    <h3>{product.productName}</h3>

                                    {product.productDescription && (
                                        <p className="cart-item-description">
                                            {product.productDescription}
                                        </p>
                                    )}

                                    <div className="cart-item-price">
                                        {formatPrice(
                                            product.specialPrice || product.price
                                        )}
                                    </div>

                                    <div className="cart-item-actions">
                                        <div className="cart-quantity">
                                            <button
                                                onClick={() =>
                                                    updateQuantity(
                                                        product.productId,
                                                        "delete"
                                                    )
                                                }
                                                disabled={
                                                    updatingProductId ===
                                                    product.productId
                                                }
                                                aria-label="Decrease quantity"
                                            >
                                                −
                                            </button>

                                            <span>{product.quantity}</span>

                                            <button
                                                onClick={() =>
                                                    updateQuantity(
                                                        product.productId,
                                                        "add"
                                                    )
                                                }
                                                disabled={
                                                    updatingProductId ===
                                                    product.productId
                                                }
                                                aria-label="Increase quantity"
                                            >
                                                +
                                            </button>
                                        </div>

                                        <button
                                            className="cart-remove-button"
                                            onClick={() =>
                                                removeProduct(product.productId)
                                            }
                                            disabled={
                                                updatingProductId ===
                                                product.productId
                                            }
                                        >
                                            {updatingProductId === product.productId
                                                ? "Updating..."
                                                : "Remove"}
                                        </button>
                                    </div>
                                </div>

                                <div className="cart-item-total">
                                    {formatPrice(
                                        (product.specialPrice || product.price) *
                                        product.quantity
                                    )}
                                </div>
                            </div>
                        ))}
                    </div>

                    <aside className="cart-summary">
                        <h2>Order Summary</h2>

                        <div className="cart-summary-row">
                            <span>Items</span>
                            <span>
                                {cart.products.reduce(
                                    (total, product) =>
                                        total + product.quantity,
                                    0
                                )}
                            </span>
                        </div>

                        <div className="cart-summary-row">
                            <span>Subtotal</span>
                            <span>{formatPrice(cart.totalPrice)}</span>
                        </div>

                        <div className="cart-summary-row">
                            <span>Delivery</span>
                            <span className="cart-free">FREE</span>
                        </div>

                        <div className="cart-summary-divider"></div>

                        <div className="cart-summary-total">
                            <span>Total</span>
                            <strong>{formatPrice(cart.totalPrice)}</strong>
                        </div>

                        <button
                            className="cart-checkout-button"
                            onClick={() => navigate("/checkout")}
                        >
                            Proceed to Checkout
                        </button>

                        <p className="cart-secure-note">
                            Secure checkout experience with SHOPORA.
                        </p>
                    </aside>
                </div>
            </div>
        </div>
    );
}

export default Cart;
