
import { useEffect, useState } from "react";
import axios from "axios";
import { Link } from "react-router-dom";
import {
    Package,
    ChevronDown,
    ChevronUp,
    CalendarDays,
    CreditCard,
    ShoppingBag,
    RefreshCw,
} from "lucide-react";

import api from "../services/api";
import "./Orders.css";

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

const IMAGE_BASE_URL = "http://localhost:8080/images/";

function Orders() {
    const [orders, setOrders] = useState<Order[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [expandedOrderId, setExpandedOrderId] = useState<number | null>(null);

    const formatPrice = (price: number) =>
        `â‚¹${Number(price || 0).toLocaleString("en-IN", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2,
        })}`;

    const formatDate = (date: string) => {
        if (!date) return "Date unavailable";

        return new Date(date).toLocaleString("en-IN", {
            day: "numeric",
            month: "short",
            year: "numeric",
            hour: "2-digit",
            minute: "2-digit",
        });
    };

    const fetchOrders = async () => {
        try {
            setLoading(true);
            setError("");

            const response = await api.get<Order[]>("/order/user/orders");
            setOrders(response.data ?? []);
        } catch (err) {
            if (axios.isAxiosError(err)) {
                setError(
                    err.response?.data?.message ||
                    "Unable to load your orders. Please try again."
                );
            } else {
                setError("Something went wrong while loading your orders.");
            }
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchOrders();
    }, []);

    const toggleOrder = (orderId: number) => {
        setExpandedOrderId((current) =>
            current === orderId ? null : orderId
        );
    };

    const getPaymentStatus = (order: Order) => {
        const status = order.payment?.pgPaymentStatus;

        if (status) {
            return status.replaceAll("_", " ");
        }

        return order.payment?.paymentType === "COD"
            ? "PAYMENT ON DELIVERY"
            : "UNKNOWN";
    };

    const getPaymentClass = (order: Order) => {
        const status = order.payment?.pgPaymentStatus?.toUpperCase();

        if (status === "SUCCESS") return "payment-success";
        if (status === "PENDING") return "payment-pending";

        return "payment-neutral";
    };

    if (loading) {
        return (
            <div className="orders-page">
                <div className="orders-message">
                    <div className="orders-spinner"></div>
                    <p>Loading your orders...</p>
                </div>
            </div>
        );
    }

    if (error) {
        return (
            <div className="orders-page">
                <div className="orders-message orders-error">
                    <Package size={42} />
                    <h2>Unable to load orders</h2>
                    <p>{error}</p>
                    <button onClick={fetchOrders}>
                        <RefreshCw size={16} />
                        Try Again
                    </button>
                </div>
            </div>
        );
    }

    if (orders.length === 0) {
        return (
            <div className="orders-page">
                <div className="orders-message orders-empty">
                    <div className="orders-empty-icon">
                        <ShoppingBag size={34} />
                    </div>
                    <h1>No orders yet</h1>
                    <p>
                        You haven't placed any orders yet.
                        Your purchases will appear here.
                    </p>
                    <a href="/products" className="orders-shop-button">
                        Start Shopping
                    </a>
                </div>
            </div>
        );
    }

    return (
        <div className="orders-page">
            <div className="orders-container">
                <div className="orders-header">
                    <div>
                        <p className="orders-eyebrow">SHOPORA ACCOUNT</p>
                        <h1>My Orders</h1>
                        <p>Track and manage your purchases.</p>
                    </div>

                    <div className="orders-count">
                        <Package size={19} />
                        {orders.length} {orders.length === 1 ? "Order" : "Orders"}
                    </div>
                </div>

                <div className="orders-list">
                    {orders.map((order) => {
                        const isExpanded = expandedOrderId === order.orderId;

                        return (
                            <article className="order-card" key={order.orderId}>
                                <div className="order-card-header">
                                    <div className="order-main-info">
                                        <div className="order-icon">
                                            <Package size={22} />
                                        </div>

                                        <div>
                                            <h3>Order #{order.orderId}</h3>
                                            <p>
                                                <CalendarDays size={14} />
                                                {formatDate(order.orderDate)}
                                            </p>
                                        </div>
                                    </div>

                                    <div className="order-status">
                                        {order.orderStatus.replaceAll("_", " ")}
                                    </div>
                                </div>

                                <div className="order-card-summary">
                                    <div className="order-summary-item">
                                        <span>Items</span>
                                        <strong>
                                            {order.orderItems.reduce(
                                                (total, item) => total + item.quantity,
                                                0
                                            )}
                                        </strong>
                                    </div>

                                    <div className="order-summary-item">
                                        <span>Payment</span>
                                        <strong className={getPaymentClass(order)}>
                                            {getPaymentStatus(order)}
                                        </strong>
                                    </div>

                                    <div className="order-summary-item order-total">
                                        <span>Total Amount</span>
                                        <strong>{formatPrice(order.totalPrice)}</strong>
                                    </div>

                                    <button
                                        className="order-details-button"
                                        onClick={() => toggleOrder(order.orderId)}
                                    >
                                        {isExpanded ? "Hide Details" : "View Details"}
                                        {isExpanded ? (
                                            <ChevronUp size={17} />
                                        ) : (
                                            <ChevronDown size={17} />
                                        )}
                                    </button>
                                    <Link to={`/orders/${order.orderId}`} className="order-details-button">
                                        Full Details
                                    </Link>
                                </div>

                                {isExpanded && (
                                    <div className="order-details">
                                        <h4>Products Ordered</h4>

                                        <div className="order-products">
                                            {order.orderItems.map((item) => (
                                                <div
                                                    className="order-product"
                                                    key={item.orderItemId}
                                                >
                                                    <div className="order-product-image">
                                                        {item.product?.image ? (
                                                            <img
                                                                src={`${IMAGE_BASE_URL}${item.product.image}`}
                                                                alt={item.product.productName}
                                                            />
                                                        ) : (
                                                            <Package size={25} />
                                                        )}
                                                    </div>

                                                    <div className="order-product-info">
                                                        <h5>
                                                            {item.product?.productName ||
                                                                "Product"}
                                                        </h5>
                                                        <p>Quantity: {item.quantity}</p>
                                                        <span>
                                                            {formatPrice(
                                                                item.orderedProductPrice
                                                            )}{" "}
                                                            each
                                                        </span>
                                                    </div>

                                                    <strong>
                                                        {formatPrice(
                                                            item.orderedProductPrice *
                                                            item.quantity
                                                        )}
                                                    </strong>
                                                </div>
                                            ))}
                                        </div>

                                        <div className="order-payment-details">
                                            <h4>
                                                <CreditCard size={17} />
                                                Payment Information
                                            </h4>

                                            <div>
                                                <span>Payment method</span>
                                                <strong>
                                                    {order.payment?.paymentType || "N/A"}
                                                </strong>
                                            </div>

                                            <div>
                                                <span>Payment status</span>
                                                <strong className={getPaymentClass(order)}>
                                                    {getPaymentStatus(order)}
                                                </strong>
                                            </div>

                                            {order.payment?.pgName && (
                                                <div>
                                                    <span>Payment provider</span>
                                                    <strong>{order.payment.pgName}</strong>
                                                </div>
                                            )}

                                            {order.payment?.pgOrderId && (
                                                <div>
                                                    <span>Payment reference</span>
                                                    <strong className="payment-reference">
                                                        {order.payment.pgOrderId}
                                                    </strong>
                                                </div>
                                            )}

                                            {order.addressId && (
                                                <div>
                                                    <span>Delivery address ID</span>
                                                    <strong>{order.addressId}</strong>
                                                </div>
                                            )}

                                            {order.payment?.pgResponseMessage && (
                                                <p className="payment-message">
                                                    {order.payment.pgResponseMessage}
                                                </p>
                                            )}
                                        </div>

                                        <div className="order-details-total">
                                            <span>Order Total</span>
                                            <strong>
                                                {formatPrice(order.totalPrice)}
                                            </strong>
                                        </div>
                                    </div>
                                )}
                            </article>
                        );
                    })}
                </div>
            </div>
        </div>
    );
}

export default Orders;

