
import { useEffect, useState } from "react";
import { useNavigate, useParams, Link } from "react-router-dom";
import axios from "axios";
import {
    ArrowLeft,
    Package,
    MapPin,
    CreditCard,
    CalendarDays,
    CheckCircle2,
    ShoppingBag,
} from "lucide-react";

import api from "../services/api";
import "./OrderDetails.css";

interface Product {
    productId: number;
    productName: string;
    productDescription?: string;
    price: number;
    specialPrice?: number;
    image?: string;
}

interface OrderItem {
    orderItemId: number;
    product: Product;
    quantity: number;
    discount?: number;
    orderedProductPrice: number;
}

interface Payment {
    paymentId: number;
    paymentType: string;
    pgOrderId?: string;
    pgPaymentId?: string;
    pgPaymentStatus?: string;
    pgResponseMessage?: string;
    pgName?: string;
}

interface Order {
    orderId: number;
    email: string;
    orderItems: OrderItem[];
    orderDate: string;
    totalPrice: number;
    orderStatus: string;
    addressId?: number;
    payment?: Payment;
}

interface Address {
    addressId: number;
    street: string;
    buildingName: string;
    city: string;
    state: string;
    country: string;
    pincode: string;
}

const IMAGE_BASE_URL = "http://localhost:8080/images/";

function OrderDetails() {
    const { orderId } = useParams();
    const navigate = useNavigate();

    const [order, setOrder] = useState<Order | null>(null);
    const [address, setAddress] = useState<Address | null>(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const formatPrice = (price: number) =>
        `₹${Number(price || 0).toLocaleString("en-IN", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2,
        })}`;

    const formatDate = (date: string) =>
        new Date(date).toLocaleString("en-IN", {
            day: "numeric",
            month: "long",
            year: "numeric",
            hour: "2-digit",
            minute: "2-digit",
        });

    useEffect(() => {
        const fetchOrderDetails = async () => {
            try {
                setLoading(true);
                setError("");

                const response = await api.get<Order>(
                    `/order/user/orders/${orderId}`
                );

                setOrder(response.data);

                if (response.data.addressId) {
                    try {
                        const addressResponse = await api.get<Address>(
                            `/addresses/${response.data.addressId}`
                        );

                        setAddress(addressResponse.data);
                    } catch {
                        setAddress(null);
                    }
                }
            } catch (err) {
                if (axios.isAxiosError(err)) {
                    setError(
                        err.response?.data?.message ||
                        "Unable to load this order."
                    );
                } else {
                    setError("Something went wrong.");
                }
            } finally {
                setLoading(false);
            }
        };

        if (orderId) {
            fetchOrderDetails();
        }
    }, [orderId]);

    if (loading) {
        return (
            <div className="order-details-page">
                <div className="order-details-message">
                    <div className="order-details-spinner" />
                    <p>Loading order details...</p>
                </div>
            </div>
        );
    }

    if (error || !order) {
        return (
            <div className="order-details-page">
                <div className="order-details-message">
                    <Package size={42} />
                    <h2>Order not found</h2>
                    <p>{error || "This order could not be found."}</p>
                    <button onClick={() => navigate("/orders")}>
                        Back to My Orders
                    </button>
                </div>
            </div>
        );
    }

    const paymentStatus =
        order.payment?.pgPaymentStatus ||
        (order.payment?.paymentType === "COD" ? "PAYMENT ON DELIVERY" : "UNKNOWN");

    return (
        <div className="order-details-page">
            <div className="order-details-container">

                <Link to="/orders" className="order-back-link">
                    <ArrowLeft size={18} />
                    Back to My Orders
                </Link>

                <div className="order-details-header">
                    <div>
                        <p className="order-details-eyebrow">SHOPORA PURCHASE</p>
                        <h1>Order #{order.orderId}</h1>
                        <p>Your order information and purchase summary.</p>
                    </div>

                    <div className="order-details-status">
                        <CheckCircle2 size={18} />
                        {order.orderStatus.replaceAll("_", " ")}
                    </div>
                </div>

                <div className="order-details-meta">
                    <div>
                        <CalendarDays size={20} />
                        <div>
                            <span>Order Date</span>
                            <strong>{formatDate(order.orderDate)}</strong>
                        </div>
                    </div>

                    <div>
                        <ShoppingBag size={20} />
                        <div>
                            <span>Total Items</span>
                            <strong>
                                {order.orderItems.reduce(
                                    (total, item) => total + item.quantity,
                                    0
                                )}
                            </strong>
                        </div>
                    </div>

                    <div>
                        <Package size={20} />
                        <div>
                            <span>Order Total</span>
                            <strong>{formatPrice(order.totalPrice)}</strong>
                        </div>
                    </div>
                </div>

                <div className="order-details-layout">
                    <section className="order-details-main">
                        <div className="order-details-section">
                            <h2>Items in Your Order</h2>

                            {order.orderItems.map((item) => (
                                <div className="order-detail-product" key={item.orderItemId}>
                                    <div className="order-detail-product-image">
                                        {item.product?.image ? (
                                            <img
                                                src={`${IMAGE_BASE_URL}${item.product.image}`}
                                                alt={item.product.productName}
                                            />
                                        ) : (
                                            <Package size={28} />
                                        )}
                                    </div>

                                    <div className="order-detail-product-info">
                                        <h3>{item.product?.productName || "Product"}</h3>
                                        <p>Quantity: {item.quantity}</p>
                                        <span>
                                            {formatPrice(item.orderedProductPrice)} each
                                        </span>
                                    </div>

                                    <strong>
                                        {formatPrice(
                                            item.orderedProductPrice * item.quantity
                                        )}
                                    </strong>
                                </div>
                            ))}

                            <div className="order-detail-total">
                                <span>Total Amount</span>
                                <strong>{formatPrice(order.totalPrice)}</strong>
                            </div>
                        </div>
                    </section>

                    <aside className="order-details-sidebar">
                        <div className="order-details-section">
                            <h2>
                                <MapPin size={19} />
                                Delivery Address
                            </h2>

                            {address ? (
                                <div className="order-address">
                                    <strong>{address.buildingName}</strong>
                                    <p>{address.street}</p>
                                    <p>
                                        {address.city}, {address.state}
                                    </p>
                                    <p>{address.country} - {address.pincode}</p>
                                </div>
                            ) : (
                                <p className="order-muted">
                                    Delivery address information is unavailable.
                                </p>
                            )}
                        </div>

                        <div className="order-details-section">
                            <h2>
                                <CreditCard size={19} />
                                Payment Information
                            </h2>

                            <div className="order-info-row">
                                <span>Method</span>
                                <strong>{order.payment?.paymentType || "N/A"}</strong>
                            </div>

                            <div className="order-info-row">
                                <span>Status</span>
                                <strong>{paymentStatus.replaceAll("_", " ")}</strong>
                            </div>

                            {order.payment?.pgName && (
                                <div className="order-info-row">
                                    <span>Provider</span>
                                    <strong>{order.payment.pgName}</strong>
                                </div>
                            )}

                            {order.payment?.pgOrderId && (
                                <div className="order-info-row">
                                    <span>Payment Reference</span>
                                    <strong className="order-reference">
                                        {order.payment.pgOrderId}
                                    </strong>
                                </div>
                            )}

                            {order.payment?.pgResponseMessage && (
                                <p className="order-payment-message">
                                    {order.payment.pgResponseMessage}
                                </p>
                            )}
                        </div>
                    </aside>
                </div>
            </div>
        </div>
    );
}

export default OrderDetails;
