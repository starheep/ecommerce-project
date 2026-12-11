
import { useEffect, useState } from "react";
import axios from "axios";
import api from "../services/api";
import "./Product.css";

interface Product {
    productId: number;
    productName: string;
    productDescription: string;
    quantity: number;
    price: number;
    discount: number;
    image: string;
    specialPrice: number;
}

interface ProductResponse {
    response: Product[] | null;
    pageNumber: number;
    pageSize: number;
    totalElements: number;
    totalPages: number;
    lastPage: boolean;
}

const IMAGE_BASE_URL = "http://localhost:8080/images/";

function Products() {
    const [products, setProducts] = useState<Product[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);

    const [addingProductId, setAddingProductId] = useState<number | null>(null);
    const [cartMessage, setCartMessage] = useState("");
    const [cartError, setCartError] = useState("");

    useEffect(() => {
        const fetchProducts = async () => {
            try {
                setLoading(true);
                setError("");

                const response = await api.get<ProductResponse>(
                    "/public/products",
                    {
                        params: {
                            pageNumber: page,
                            pageSize: 12,
                            sortBy: "productId",
                            dir: "asc",
                        },
                    }
                );

                setProducts(response.data.response ?? []);
                setTotalPages(response.data.totalPages ?? 0);
            } catch (err) {
                console.error("Failed to fetch products:", err);
                setError("Unable to load products. Please try again.");
            } finally {
                setLoading(false);
            }
        };

        fetchProducts();
    }, [page]);

    const getProductImageUrl = (image: string) => {
        if (!image) return "";
        return `${IMAGE_BASE_URL}${encodeURIComponent(image)}`;
    };

    const handleAddToCart = async (productId: number) => {
        try {
            setAddingProductId(productId);
            setCartMessage("");
            setCartError("");

            await api.post(
                `/carts/products/${productId}/quantity/1`
            );

            setCartMessage("Product added to your cart successfully!");
        } catch (err) {
            console.error("Failed to add product to cart:", err);

            if (axios.isAxiosError(err) && err.response?.status === 401) {
                setCartError("Please log in to add products to your cart.");
            } else if (
                axios.isAxiosError(err) &&
                err.response?.status === 403
            ) {
                setCartError(
                    "Your session may have expired. Please refresh and log in again."
                );
            } else {
                setCartError(
                    "Unable to add product to cart. Please try again."
                );
            }
        } finally {
            setAddingProductId(null);
        }
    };

    if (loading) {
        return <div className="products-message">Loading products...</div>;
    }

    if (error) {
        return <div className="products-message">{error}</div>;
    }

    return (
        <main className="products-page">
            <div className="products-heading">
                <p className="products-eyebrow">OUR COLLECTION</p>
                <h1>Explore Products</h1>
                <p>Discover something you'll love.</p>
            </div>

            {cartMessage && (
                <p className="cart-success-message" role="status">
                    {cartMessage}
                </p>
            )}

            {cartError && (
                <p className="cart-error-message" role="alert">
                    {cartError}
                </p>
            )}

            {products.length === 0 ? (
                <div className="products-message">
                    No products available yet.
                </div>
            ) : (
                <div className="products-grid">
                    {products.map((product) => (
                        <article
                            className="product-card"
                            key={product.productId}
                        >
                            <div className="product-image-container">
                                <div className="product-image-fallback">
                                    {product.productName
                                        ?.charAt(0)
                                        ?.toUpperCase() || "P"}
                                </div>

                                {product.image && (
                                    <img
                                        src={getProductImageUrl(product.image)}
                                        alt={
                                            product.productName ||
                                            "Shopora product"
                                        }
                                        className="product-image"
                                        onError={(event) => {
                                            event.currentTarget.style.display =
                                                "none";
                                        }}
                                    />
                                )}

                                {(product.discount ?? 0) > 0 && (
                                    <span className="product-discount">
                                        {product.discount}% OFF
                                    </span>
                                )}
                            </div>

                            <div className="product-details">
                                <h3>{product.productName}</h3>

                                <p className="product-description">
                                    {product.productDescription}
                                </p>

                                <div className="product-pricing">
                                    <span className="product-special-price">
                                        ₹
                                        {(
                                            product.specialPrice ??
                                            product.price ??
                                            0
                                        ).toLocaleString("en-IN")}
                                    </span>

                                    {(product.discount ?? 0) > 0 && (
                                        <span className="product-original-price">
                                            ₹
                                            {(product.price ?? 0).toLocaleString(
                                                "en-IN"
                                            )}
                                        </span>
                                    )}
                                </div>

                                <p className="product-stock">
                                    {(product.quantity ?? 0) > 0
                                        ? "In Stock"
                                        : "Out of Stock"}
                                </p>

                                <button
                                    className="product-add-button"
                                    disabled={
                                        (product.quantity ?? 0) <= 0 ||
                                        addingProductId === product.productId
                                    }
                                    onClick={() =>
                                        handleAddToCart(product.productId)
                                    }
                                >
                                    {addingProductId === product.productId
                                        ? "Adding..."
                                        : (product.quantity ?? 0) > 0
                                            ? "Add to Cart"
                                            : "Sold Out"}
                                </button>
                            </div>
                        </article>
                    ))}
                </div>
            )}

            {totalPages > 1 && (
                <div className="products-pagination">
                    <button
                        disabled={page === 0}
                        onClick={() => setPage((current) => current - 1)}
                    >
                        Previous
                    </button>

                    <span>
                        Page {page + 1} of {totalPages}
                    </span>

                    <button
                        disabled={page + 1 >= totalPages}
                        onClick={() => setPage((current) => current + 1)}
                    >
                        Next
                    </button>
                </div>
            )}
        </main>
    );
}

export default Products;
