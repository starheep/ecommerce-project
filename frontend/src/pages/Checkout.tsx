
import { useEffect, useState } from "react";
import type { ChangeEvent, FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import axios from "axios";

import api from "../services/api";
import { useAuth } from "../context/AuthContext";
import "./Checkout.css";

interface Address {
    addressId: number;
    street: string;
    buildingName: string;
    city: string;
    state: string;
    country: string;
    pincode: string;
}

interface AddressFormData {
    street: string;
    buildingName: string;
    city: string;
    state: string;
    country: string;
    pincode: string;
}

interface CartProduct {
    productId: number;
    productName: string;
    quantity: number;
    price: number;
    specialPrice: number;
    image: string;
}

interface CartData {
    cartId: number;
    totalPrice: number;
    products: CartProduct[];
}

interface OrderItem {
    orderItemId: number;
    product: CartProduct;
    quantity: number;
    orderedProductPrice: number;
    discount: number;
}

interface OrderData {
    orderId: number;
    email: string;
    orderItems: OrderItem[];
    orderDate: string;
    totalPrice: number;
    orderStatus: string;
    addressId: number;
    payment?: {
        paymentType: string;
        pgPaymentStatus: string;
        pgResponseMessage: string;
        pgName: string;
    };
}

const initialAddressForm: AddressFormData = {
    street: "",
    buildingName: "",
    city: "",
    state: "",
    country: "India",
    pincode: "",
};

function Checkout() {
    const { user, loading: authLoading } = useAuth();
    const navigate = useNavigate();

    const [addresses, setAddresses] = useState<Address[]>([]);
    const [cart, setCart] = useState<CartData | null>(null);

    const [selectedAddressId, setSelectedAddressId] = useState<number | null>(
        null
    );

    const [paymentType, setPaymentType] = useState<"COD" | "RAZORPAY">("COD");

    const [loading, setLoading] = useState(true);
    const [savingAddress, setSavingAddress] = useState(false);
    const [placingOrder, setPlacingOrder] = useState(false);

    const [showAddressForm, setShowAddressForm] = useState(false);
    const [addressForm, setAddressForm] =
        useState<AddressFormData>(initialAddressForm);

    const [error, setError] = useState("");
    const [successOrder, setSuccessOrder] = useState<OrderData | null>(null);

    const formatPrice = (price: number) =>
        `₹${Number(price || 0).toLocaleString("en-IN", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2,
        })}`;

    useEffect(() => {
        if (!authLoading && !user) {
            navigate("/login", { replace: true });
        }
    }, [authLoading, user, navigate]);

    useEffect(() => {
        if (!user) {
            return;
        }

        const fetchCheckoutData = async () => {
            try {
                setLoading(true);
                setError("");

                const [addressResponse, cartResponse] = await Promise.all([
                    api.get<Address[]>("/addresses"),
                    api.get<CartData>("/carts/user/cart"),
                ]);

                setAddresses(addressResponse.data);
                setCart(cartResponse.data);

                if (addressResponse.data.length > 0) {
                    setSelectedAddressId(
                        addressResponse.data[0].addressId
                    );
                }
            } catch (err) {
                if (axios.isAxiosError(err)) {
                    setError(
                        err.response?.data?.message ||
                        "Unable to load checkout details. Please try again."
                    );
                } else {
                    setError("Something went wrong while loading checkout.");
                }
            } finally {
                setLoading(false);
            }
        };

        fetchCheckoutData();
    }, [user]);

    const handleAddressChange = (
        event: ChangeEvent<HTMLInputElement>
    ) => {
        const { name, value } = event.target;

        setAddressForm((previous) => ({
            ...previous,
            [name]: value,
        }));
    };

    const handleSaveAddress = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();

        try {
            setSavingAddress(true);
            setError("");

            const response = await api.post<Address>(
                "/addresses",
                addressForm
            );

            setAddresses((previous) => [...previous, response.data]);
            setSelectedAddressId(response.data.addressId);

            setAddressForm(initialAddressForm);
            setShowAddressForm(false);
        } catch (err) {
            if (axios.isAxiosError(err)) {
                setError(
                    err.response?.data?.message ||
                    "Unable to save address. Please check your details."
                );
            } else {
                setError("Something went wrong while saving the address.");
            }
        } finally {
            setSavingAddress(false);
        }
    };

    const handlePlaceOrder = async () => {
        if (selectedAddressId === null) {
            setError("Please select a delivery address.");
            return;
        }

        if (!cart || cart.products.length === 0) {
            setError("Your cart is empty.");
            return;
        }

        try {
            setPlacingOrder(true);
            setError("");

            const response = await api.post<OrderData>(
                `/order/user/payment/${paymentType}`,
                {
                    addressId: selectedAddressId,
                }
            );

            setSuccessOrder(response.data);
            setCart(null);
        } catch (err) {
            if (axios.isAxiosError(err)) {
                setError(
                    err.response?.data?.message ||
                    "Unable to place your order. Please try again."
                );
            } else {
                setError("Something went wrong while placing your order.");
            }
        } finally {
            setPlacingOrder(false);
        }
    };

    if (authLoading || loading) {
        return (
            <div className="checkout-loading">
                <div className="checkout-spinner"></div>
                <p>Preparing your checkout...</p>
            </div>
        );
    }

    if (!user) {
        return null;
    }

    if (successOrder) {
        return (
            <div className="checkout-page">
                <div className="checkout-success">
                    <div className="checkout-success-icon">✓</div>

                    <h1>Order placed successfully!</h1>

                    <p className="checkout-success-message">
                        Thank you for shopping with SHOPORA.
                        Your order has been received.
                    </p>

                    <div className="checkout-order-details">
                        <div>
                            <span>Order ID</span>
                            <strong>#{successOrder.orderId}</strong>
                        </div>

                        <div>
                            <span>Order Status</span>
                            <strong>{successOrder.orderStatus}</strong>
                        </div>

                        <div>
                            <span>Payment Method</span>
                            <strong>
                                {successOrder.payment?.paymentType || paymentType}
                            </strong>
                        </div>

                        <div>
                            <span>Payment Status</span>
                            <strong>
                                {successOrder.payment?.pgPaymentStatus || "PENDING"}
                            </strong>
                        </div>

                        <div>
                            <span>Total Amount</span>
                            <strong>
                                {formatPrice(successOrder.totalPrice)}
                            </strong>
                        </div>
                    </div>

                    {paymentType === "RAZORPAY" && (
                        <p className="checkout-demo-notice">
                            This was a simulated Razorpay payment.
                            No real payment was processed.
                        </p>
                    )}

                    <button
                        className="checkout-primary-button"
                        onClick={() => navigate("/products")}
                    >
                        Continue Shopping
                    </button>
                </div>
            </div>
        );
    }

    if (!cart || cart.products.length === 0) {
        return (
            <div className="checkout-page">
                <div className="checkout-empty">
                    <div className="checkout-empty-icon">🛒</div>
                    <h2>Your cart is empty</h2>
                    <p>Add some products before proceeding to checkout.</p>

                    <Link
                        to="/products"
                        className="checkout-primary-button"
                    >
                        Explore Products
                    </Link>
                </div>
            </div>
        );
    }

    return (
        <div className="checkout-page">
            <div className="checkout-container">
                <div className="checkout-heading">
                    <div>
                        <p className="checkout-eyebrow">SHOPORA</p>
                        <h1>Checkout</h1>
                        <p>Complete your order in a few simple steps.</p>
                    </div>

                    <Link to="/cart" className="checkout-back-link">
                        ← Back to Cart
                    </Link>
                </div>

                {error && (
                    <div className="checkout-error">
                        {error}
                    </div>
                )}

                <div className="checkout-layout">
                    <div className="checkout-main">
                        <section className="checkout-section">
                            <div className="checkout-section-heading">
                                <div className="checkout-step-number">1</div>
                                <div>
                                    <h2>Delivery Address</h2>
                                    <p>Where should we deliver your order?</p>
                                </div>
                            </div>

                            {addresses.length > 0 ? (
                                <div className="checkout-address-list">
                                    {addresses.map((address) => (
                                        <label
                                            key={address.addressId}
                                            className={`checkout-address-card ${
                                                selectedAddressId === address.addressId
                                                    ? "selected"
                                                    : ""
                                            }`}
                                        >
                                            <input
                                                type="radio"
                                                name="deliveryAddress"
                                                value={address.addressId}
                                                checked={
                                                    selectedAddressId ===
                                                    address.addressId
                                                }
                                                onChange={() =>
                                                    setSelectedAddressId(
                                                        address.addressId
                                                    )
                                                }
                                            />

                                            <div className="checkout-address-content">
                                                <strong>
                                                    {address.buildingName}
                                                </strong>

                                                <p>
                                                    {address.street}
                                                </p>

                                                <p>
                                                    {address.city},{" "}
                                                    {address.state}{" "}
                                                    {address.pincode}
                                                </p>

                                                <p>{address.country}</p>
                                            </div>

                                            {selectedAddressId ===
                                                address.addressId && (
                                                    <span className="checkout-selected-label">
                                                    Selected
                                                </span>
                                                )}
                                        </label>
                                    ))}
                                </div>
                            ) : (
                                <div className="checkout-no-address">
                                    <p>You haven't added a delivery address yet.</p>
                                </div>
                            )}

                            {!showAddressForm ? (
                                <button
                                    className="checkout-outline-button"
                                    onClick={() => setShowAddressForm(true)}
                                >
                                    + Add New Address
                                </button>
                            ) : (
                                <form
                                    className="checkout-address-form"
                                    onSubmit={handleSaveAddress}
                                >
                                    <h3>Add Delivery Address</h3>

                                    <div className="checkout-form-grid">
                                        <div className="checkout-form-group">
                                            <label htmlFor="buildingName">
                                                Building / House Name
                                            </label>
                                            <input
                                                id="buildingName"
                                                name="buildingName"
                                                value={addressForm.buildingName}
                                                onChange={handleAddressChange}
                                                required
                                                placeholder="Apartment or house name"
                                            />
                                        </div>

                                        <div className="checkout-form-group">
                                            <label htmlFor="street">
                                                Street
                                            </label>
                                            <input
                                                id="street"
                                                name="street"
                                                value={addressForm.street}
                                                onChange={handleAddressChange}
                                                required
                                                placeholder="Street / Area"
                                            />
                                        </div>

                                        <div className="checkout-form-group">
                                            <label htmlFor="city">City</label>
                                            <input
                                                id="city"
                                                name="city"
                                                value={addressForm.city}
                                                onChange={handleAddressChange}
                                                required
                                                placeholder="City"
                                            />
                                        </div>

                                        <div className="checkout-form-group">
                                            <label htmlFor="state">State</label>
                                            <input
                                                id="state"
                                                name="state"
                                                value={addressForm.state}
                                                onChange={handleAddressChange}
                                                required
                                                placeholder="State"
                                            />
                                        </div>

                                        <div className="checkout-form-group">
                                            <label htmlFor="country">Country</label>
                                            <input
                                                id="country"
                                                name="country"
                                                value={addressForm.country}
                                                onChange={handleAddressChange}
                                                required
                                                placeholder="Country"
                                            />
                                        </div>

                                        <div className="checkout-form-group">
                                            <label htmlFor="pincode">PIN Code</label>
                                            <input
                                                id="pincode"
                                                name="pincode"
                                                value={addressForm.pincode}
                                                onChange={handleAddressChange}
                                                required
                                                placeholder="PIN Code"
                                            />
                                        </div>
                                    </div>

                                    <div className="checkout-form-actions">
                                        <button
                                            type="button"
                                            className="checkout-cancel-button"
                                            onClick={() => {
                                                setShowAddressForm(false);
                                                setAddressForm(initialAddressForm);
                                            }}
                                        >
                                            Cancel
                                        </button>

                                        <button
                                            type="submit"
                                            className="checkout-primary-button"
                                            disabled={savingAddress}
                                        >
                                            {savingAddress
                                                ? "Saving..."
                                                : "Save Address"}
                                        </button>
                                    </div>
                                </form>
                            )}
                        </section>

                        <section className="checkout-section">
                            <div className="checkout-section-heading">
                                <div className="checkout-step-number">2</div>
                                <div>
                                    <h2>Payment Method</h2>
                                    <p>Choose how you want to pay.</p>
                                </div>
                            </div>

                            <div className="checkout-payment-options">
                                <label
                                    className={`checkout-payment-card ${
                                        paymentType === "COD" ? "selected" : ""
                                    }`}
                                >
                                    <input
                                        type="radio"
                                        name="paymentType"
                                        checked={paymentType === "COD"}
                                        onChange={() => setPaymentType("COD")}
                                    />

                                    <div>
                                        <strong>Cash on Delivery</strong>
                                        <p>Pay when your order arrives.</p>
                                    </div>
                                </label>

                                <label
                                    className={`checkout-payment-card ${
                                        paymentType === "RAZORPAY"
                                            ? "selected"
                                            : ""
                                    }`}
                                >
                                    <input
                                        type="radio"
                                        name="paymentType"
                                        checked={paymentType === "RAZORPAY"}
                                        onChange={() =>
                                            setPaymentType("RAZORPAY")
                                        }
                                    />

                                    <div>
                                        <strong>Demo Razorpay Payment</strong>
                                        <p>
                                            Simulated online payment for project
                                            demonstration.
                                        </p>
                                    </div>
                                </label>
                            </div>

                            {paymentType === "RAZORPAY" && (
                                <div className="checkout-demo-notice">
                                    Demo mode: no real payment gateway is
                                    connected and no money will be charged.
                                </div>
                            )}
                        </section>
                    </div>

                    <aside className="checkout-summary">
                        <h2>Order Summary</h2>

                        <div className="checkout-summary-products">
                            {cart.products.map((product) => (
                                <div
                                    className="checkout-summary-product"
                                    key={product.productId}
                                >
                                    <div className="checkout-product-info">
                                        <strong>{product.productName}</strong>
                                        <span>
                                            Qty: {product.quantity}
                                        </span>
                                    </div>

                                    <strong>
                                        {formatPrice(
                                            (product.specialPrice || product.price) *
                                            product.quantity
                                        )}
                                    </strong>
                                </div>
                            ))}
                        </div>

                        <div className="checkout-summary-divider"></div>

                        <div className="checkout-summary-row">
                            <span>Subtotal</span>
                            <span>{formatPrice(cart.totalPrice)}</span>
                        </div>

                        <div className="checkout-summary-row">
                            <span>Delivery</span>
                            <span className="checkout-free">FREE</span>
                        </div>

                        <div className="checkout-summary-divider"></div>

                        <div className="checkout-summary-total">
                            <span>Total Amount</span>
                            <strong>{formatPrice(cart.totalPrice)}</strong>
                        </div>

                        <button
                            className="checkout-primary-button checkout-place-order"
                            onClick={handlePlaceOrder}
                            disabled={
                                placingOrder ||
                                selectedAddressId === null ||
                                cart.products.length === 0
                            }
                        >
                            {placingOrder
                                ? "Placing Order..."
                                : "Place Order"}
                        </button>

                        <p className="checkout-secure-note">
                            Your order details are securely submitted to SHOPORA.
                        </p>
                    </aside>
                </div>
            </div>
        </div>
    );
}

export default Checkout;
