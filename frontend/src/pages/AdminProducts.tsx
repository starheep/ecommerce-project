
import { useEffect, useState } from "react";
import type { ChangeEvent, FormEvent } from "react";
import api from "../services/api";
import "./AdminProducts.css";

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

interface Category {
    categoryId: number;
    categoryName: string;
}

interface CategoryResponse {
    categories: Category[] | null;
    pageNumber: number;
    pageSize: number;
    totalElements: number;
    totalPages: number;
    lastPage: boolean;
}

const IMAGE_BASE_URL = "http://localhost:8080/images/";

function AdminProducts() {
    const [products, setProducts] = useState<Product[]>([]);
    const [categories, setCategories] = useState<Category[]>([]);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");
    const [showAddForm, setShowAddForm] = useState(false);

    const [selectedImage, setSelectedImage] = useState<File | null>(null);
    const [imagePreview, setImagePreview] = useState("");

    const [formData, setFormData] = useState({
        productName: "",
        productDescription: "",
        quantity: "",
        price: "",
        discount: "0",
        categoryId: "",
    });

    useEffect(() => {
        if (!selectedImage) {
            setImagePreview("");
            return;
        }

        const previewUrl = URL.createObjectURL(selectedImage);
        setImagePreview(previewUrl);

        return () => URL.revokeObjectURL(previewUrl);
    }, [selectedImage]);

    const loadProducts = async () => {
        try {
            setLoading(true);
            setError("");

            const response = await api.get<ProductResponse>(
                "/public/products",
                {
                    params: {
                        pageNumber: 0,
                        pageSize: 20,
                        sortBy: "productId",
                        dir: "asc",
                    },
                }
            );

            setProducts(response.data.response ?? []);
        } catch (err) {
            console.error("Error loading products:", err);
            setError("Unable to load products. Please check your connection.");
        } finally {
            setLoading(false);
        }
    };

    const loadCategories = async () => {
        try {
            const response = await api.get<CategoryResponse>(
                "/public/categories",
                {
                    params: {
                        pageNumber: 0,
                        pageSize: 100,
                        sortBy: "categoryId",
                        sortOrder: "asc",
                    },
                }
            );

            setCategories(response.data.categories ?? []);
        } catch (err) {
            console.error("Error loading categories:", err);
            setError("Unable to load categories.");
        }
    };

    useEffect(() => {
        loadProducts();
        loadCategories();
    }, []);

    const handleInputChange = (
        event: ChangeEvent<
            HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement
        >
    ) => {
        const { name, value } = event.target;

        setFormData((previous) => ({
            ...previous,
            [name]: value,
        }));
    };

    const handleImageChange = (event: ChangeEvent<HTMLInputElement>) => {
        const file = event.target.files?.[0];

        if (!file) return;

        const allowedTypes = [
            "image/jpeg",
            "image/png",
            "image/webp",
        ];

        if (!allowedTypes.includes(file.type)) {
            setError("Please select a JPG, PNG or WebP image.");
            event.target.value = "";
            return;
        }

        setError("");
        setSelectedImage(file);
    };

    const resetForm = () => {
        setFormData({
            productName: "",
            productDescription: "",
            quantity: "",
            price: "",
            discount: "0",
            categoryId: "",
        });

        setSelectedImage(null);
    };

    const handleAddProduct = async (
        event: FormEvent<HTMLFormElement>
    ) => {
        event.preventDefault();

        if (!formData.categoryId) {
            setError("Please select a category.");
            return;
        }

        try {
            setSaving(true);
            setError("");
            setSuccess("");

            const productData = {
                productName: formData.productName.trim(),
                productDescription: formData.productDescription.trim(),
                quantity: Number(formData.quantity),
                price: Number(formData.price),
                discount: Number(formData.discount),
            };

            const response = await api.post<Product>(
                `/admin/categories/${formData.categoryId}/product`,
                productData
            );

            const createdProductId = response.data?.productId;

            if (selectedImage) {
                if (!createdProductId) {
                    setSuccess(
                        "Product added, but its image could not be uploaded because the product ID was not returned."
                    );
                } else {
                    try {
                        const imageData = new FormData();
                        imageData.append("image", selectedImage);

                        await api.put(
                            `/admin/products/${createdProductId}/image`,
                            imageData
                        );

                        setSuccess("Product and image added successfully!");
                    } catch (imageError) {
                        console.error("Image upload failed:", imageError);
                        setSuccess(
                            "Product added, but image upload failed. You can try uploading it again."
                        );
                    }
                }
            } else {
                setSuccess("Product added successfully!");
            }

            resetForm();
            setShowAddForm(false);

            await loadProducts();
        } catch (err) {
            console.error("Error adding product:", err);
            setError(
                "Unable to add product. Please check your details and admin login."
            );
        } finally {
            setSaving(false);
        }
    };

    const closeForm = () => {
        if (saving) return;

        setShowAddForm(false);
        setError("");
        resetForm();
    };

    const getProductImageUrl = (image: string) => {
        if (!image) return "";
        return `${IMAGE_BASE_URL}${encodeURIComponent(image)}`;
    };

    return (
        <div className="admin-products">
            <div className="admin-products-header">
                <div>
                    <h1>Products</h1>
                    <p>Manage your store's product inventory.</p>
                </div>

                <button
                    className="admin-add-product-btn"
                    type="button"
                    onClick={() => {
                        setShowAddForm(!showAddForm);
                        setError("");
                        setSuccess("");
                    }}
                >
                    + Add Product
                </button>
            </div>

            {success && (
                <p className="admin-products-message">{success}</p>
            )}

            {showAddForm && (
                <div className="admin-product-form-card">
                    <div className="admin-product-form-heading">
                        <div>
                            <span className="admin-form-eyebrow">
                                PRODUCT MANAGEMENT
                            </span>
                            <h2>Add New Product</h2>
                            <p>
                                Enter the details below to add a product to your store.
                            </p>
                        </div>

                        <button
                            type="button"
                            className="admin-form-close"
                            onClick={closeForm}
                            aria-label="Close form"
                            disabled={saving}
                        >
                            ×
                        </button>
                    </div>

                    <form
                        className="admin-product-form"
                        onSubmit={handleAddProduct}
                    >
                        <div className="admin-form-section">
                            <h3>Basic Information</h3>
                            <p>Provide the product's name and description.</p>

                            <div className="admin-form-grid">
                                <div className="admin-form-field full-width">
                                    <label htmlFor="productName">
                                        Product Name
                                    </label>
                                    <input
                                        id="productName"
                                        name="productName"
                                        value={formData.productName}
                                        onChange={handleInputChange}
                                        placeholder="e.g. Premium Cotton T-Shirt"
                                        maxLength={100}
                                        required
                                    />
                                </div>

                                <div className="admin-form-field full-width">
                                    <label htmlFor="productDescription">
                                        Product Description
                                    </label>
                                    <textarea
                                        id="productDescription"
                                        name="productDescription"
                                        value={formData.productDescription}
                                        onChange={handleInputChange}
                                        placeholder="Describe your product, its features and benefits..."
                                        rows={4}
                                        required
                                    />
                                </div>

                                <div className="admin-form-field full-width">
                                    <label htmlFor="categoryId">
                                        Product Category
                                    </label>
                                    <select
                                        id="categoryId"
                                        name="categoryId"
                                        value={formData.categoryId}
                                        onChange={handleInputChange}
                                        required
                                    >
                                        <option value="">
                                            Choose a category
                                        </option>

                                        {categories.map((category) => (
                                            <option
                                                key={category.categoryId}
                                                value={category.categoryId}
                                            >
                                                {category.categoryName}
                                            </option>
                                        ))}
                                    </select>

                                    {categories.length === 0 && (
                                        <span className="admin-form-hint">
                                            Create a category before adding products.
                                        </span>
                                    )}
                                </div>
                            </div>
                        </div>

                        <div className="admin-form-divider" />

                        <div className="admin-form-section">
                            <h3>Pricing & Inventory</h3>
                            <p>Set the selling price, discount and available stock.</p>

                            <div className="admin-form-grid">
                                <div className="admin-form-field">
                                    <label htmlFor="price">
                                        Regular Price (₹)
                                    </label>
                                    <div className="admin-input-prefix">
                                        <span>₹</span>
                                        <input
                                            id="price"
                                            type="number"
                                            name="price"
                                            value={formData.price}
                                            onChange={handleInputChange}
                                            placeholder="0.00"
                                            min="0.01"
                                            step="0.01"
                                            required
                                        />
                                    </div>
                                </div>

                                <div className="admin-form-field">
                                    <label htmlFor="discount">
                                        Discount (%)
                                    </label>
                                    <div className="admin-input-suffix">
                                        <input
                                            id="discount"
                                            type="number"
                                            name="discount"
                                            value={formData.discount}
                                            onChange={handleInputChange}
                                            min="0"
                                            max="100"
                                            step="0.01"
                                            required
                                        />
                                        <span>%</span>
                                    </div>
                                </div>

                                <div className="admin-form-field">
                                    <label htmlFor="quantity">
                                        Stock Quantity
                                    </label>
                                    <input
                                        id="quantity"
                                        type="number"
                                        name="quantity"
                                        value={formData.quantity}
                                        onChange={handleInputChange}
                                        placeholder="Enter available quantity"
                                        min="0"
                                        step="1"
                                        required
                                    />
                                </div>
                            </div>
                        </div>

                        <div className="admin-form-divider" />

                        <div className="admin-form-section">
                            <h3>Product Image</h3>
                            <p>Upload a clear image of your product.</p>

                            <div className="admin-image-upload-area">
                                <label
                                    htmlFor="productImage"
                                    className="admin-image-upload-box"
                                >
                                    {imagePreview ? (
                                        <img
                                            src={imagePreview}
                                            alt="Selected product preview"
                                            className="admin-image-preview"
                                        />
                                    ) : (
                                        <div className="admin-image-upload-placeholder">
                                            <span className="admin-image-upload-icon">
                                                ↑
                                            </span>
                                            <strong>Click to upload an image</strong>
                                            <span>JPG, PNG or WebP</span>
                                        </div>
                                    )}
                                </label>

                                <input
                                    id="productImage"
                                    type="file"
                                    accept="image/jpeg,image/png,image/webp"
                                    onChange={handleImageChange}
                                    hidden
                                />

                                {selectedImage && (
                                    <div className="admin-selected-image-info">
                                        <span>{selectedImage.name}</span>
                                        <button
                                            type="button"
                                            onClick={() => setSelectedImage(null)}
                                        >
                                            Remove image
                                        </button>
                                    </div>
                                )}
                            </div>
                        </div>

                        {error && (
                            <p className="admin-products-error">{error}</p>
                        )}

                        <div className="admin-product-form-footer">
                            <button
                                type="button"
                                className="admin-form-cancel-btn"
                                onClick={closeForm}
                                disabled={saving}
                            >
                                Cancel
                            </button>

                            <button
                                type="submit"
                                className="admin-form-submit-btn"
                                disabled={saving || categories.length === 0}
                            >
                                {saving ? "Saving Product..." : "Save Product"}
                            </button>
                        </div>
                    </form>
                </div>
            )}

            <div className="admin-products-stats">
                <div className="admin-products-stat">
                    <span>Total Products</span>
                    <strong>{products.length}</strong>
                </div>
            </div>

            <div className="admin-products-table-container">
                <div className="admin-products-table-header">
                    <h2>All Products</h2>
                    <button
                        onClick={loadProducts}
                        className="admin-refresh-btn"
                        disabled={loading}
                    >
                        Refresh
                    </button>
                </div>

                {loading ? (
                    <p className="admin-products-message">
                        Loading products...
                    </p>
                ) : error && products.length === 0 ? (
                    <p className="admin-products-error">{error}</p>
                ) : products.length === 0 ? (
                    <div className="admin-products-empty">
                        <h3>No products yet</h3>
                        <p>
                            Your products will appear here once you add them.
                        </p>
                    </div>
                ) : (
                    <div className="admin-products-table-scroll">
                        <table className="admin-products-table">
                            <thead>
                            <tr>
                                <th>Product</th>
                                <th>Price</th>
                                <th>Discount</th>
                                <th>Special Price</th>
                                <th>Stock</th>
                            </tr>
                            </thead>

                            <tbody>
                            {products.map((product) => (
                                <tr key={product.productId}>
                                    <td>
                                        <div className="admin-product-cell">
                                            <div className="admin-product-thumbnail">
                                                <div className="admin-product-image-fallback">
                                                    {product.productName?.charAt(0)?.toUpperCase() || "P"}
                                                </div>

                                                {product.image && (
                                                    <img
                                                        src={getProductImageUrl(product.image)}
                                                        alt={product.productName}
                                                        onError={(event) => {
                                                            event.currentTarget.style.display = "none";
                                                        }}
                                                    />
                                                )}
                                            </div>

                                            <div className="admin-product-name">
                                                <strong>
                                                    {product.productName}
                                                </strong>
                                                <span>
                                                        {product.productDescription}
                                                    </span>
                                            </div>
                                        </div>
                                    </td>

                                    <td>
                                        ₹{product.price?.toLocaleString("en-IN")}
                                    </td>

                                    <td>{product.discount}%</td>

                                    <td>
                                        ₹{product.specialPrice?.toLocaleString("en-IN")}
                                    </td>

                                    <td>
                                            <span
                                                className={
                                                    product.quantity > 0
                                                        ? "admin-stock-in"
                                                        : "admin-stock-out"
                                                }
                                            >
                                                {product.quantity > 0
                                                    ? `${product.quantity} available`
                                                    : "Out of stock"}
                                            </span>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </div>
        </div>
    );
}

export default AdminProducts;
