
import { useEffect, useState } from "react";
import { Plus, Trash2, Tags, RefreshCw } from "lucide-react";
import api from "../services/api";
import "./AdminCategories.css";

interface Category {
    categoryId: number;
    categoryName: string;
}

interface CategoryResponse {
    categories: Category[];
}

function AdminCategories() {
    const [categories, setCategories] = useState<Category[]>([]);
    const [categoryName, setCategoryName] = useState("");
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");

    const loadCategories = async () => {
        try {
            setLoading(true);
            setError("");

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
            setError("Unable to load categories. Please try again.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadCategories();
    }, []);

    const handleAddCategory = async (
        event: import("react").FormEvent<HTMLFormElement>
    ) => {
        event.preventDefault();

        const trimmedName = categoryName.trim();

        if (!trimmedName) {
            setError("Please enter a category name.");
            return;
        }

        try {
            setSaving(true);
            setError("");
            setSuccess("");

            await api.post("/admin/categories", {
                categoryName: trimmedName,
            });

            setCategoryName("");
            setSuccess("Category added successfully.");

            await loadCategories();
        } catch (err: any) {
            console.error("Error adding category:", err);

            setError(
                err.response?.data?.message ??
                "Unable to add category. Please check your admin login."
            );
        } finally {
            setSaving(false);
        }
    };

    const handleDeleteCategory = async (categoryId: number) => {
        const confirmed = window.confirm(
            "Are you sure you want to delete this category?"
        );

        if (!confirmed) return;

        try {
            setError("");
            setSuccess("");

            await api.delete(`/admin/categories/${categoryId}`);

            setSuccess("Category deleted successfully.");
            await loadCategories();
        } catch (err: any) {
            console.error("Error deleting category:", err);

            setError(
                err.response?.data?.message ??
                "Unable to delete category. It may contain products."
            );
        }
    };

    return (
        <div className="admin-categories">
            <div className="categories-heading">
                <div>
                    <p className="admin-eyebrow">STORE ORGANIZATION</p>
                    <h1>Categories</h1>
                    <p>Organize your products into manageable categories.</p>
                </div>

                <button
                    className="categories-refresh-button"
                    onClick={loadCategories}
                    disabled={loading}
                >
                    <RefreshCw size={17} />
                    Refresh
                </button>
            </div>

            <div className="categories-summary">
                <div className="categories-summary-icon">
                    <Tags size={23} />
                </div>

                <div>
                    <span>Total Categories</span>
                    <strong>{categories.length}</strong>
                </div>
            </div>

            <section className="categories-form-card">
                <div className="categories-card-heading">
                    <div>
                        <h2>Add New Category</h2>
                        <p>Create a category for your store products.</p>
                    </div>
                </div>

                <form onSubmit={handleAddCategory}>
                    <div className="categories-input-group">
                        <label htmlFor="categoryName">
                            Category Name
                        </label>

                        <input
                            id="categoryName"
                            type="text"
                            placeholder="e.g. Electronics"
                            value={categoryName}
                            onChange={(event) =>
                                setCategoryName(event.target.value)
                            }
                            maxLength={100}
                        />
                    </div>

                    <button
                        type="submit"
                        className="admin-primary-button"
                        disabled={saving}
                    >
                        <Plus size={18} />
                        {saving ? "Adding..." : "Add Category"}
                    </button>
                </form>

                {error && (
                    <p className="categories-message error">
                        {error}
                    </p>
                )}

                {success && (
                    <p className="categories-message success">
                        {success}
                    </p>
                )}
            </section>

            <section className="categories-list-card">
                <div className="categories-card-heading">
                    <div>
                        <h2>All Categories</h2>
                        <p>
                            Manage the categories available in your store.
                        </p>
                    </div>
                </div>

                {loading ? (
                    <div className="categories-empty">
                        Loading categories...
                    </div>
                ) : categories.length === 0 ? (
                    <div className="categories-empty">
                        <Tags size={35} />
                        <h3>No categories yet</h3>
                        <p>
                            Add your first category using the form above.
                        </p>
                    </div>
                ) : (
                    <div className="categories-table-wrapper">
                        <table className="categories-table">
                            <thead>
                            <tr>
                                <th>ID</th>
                                <th>Category Name</th>
                                <th>Action</th>
                            </tr>
                            </thead>

                            <tbody>
                            {categories.map((category) => (
                                <tr key={category.categoryId}>
                                    <td>#{category.categoryId}</td>

                                    <td>
                                        <strong>
                                            {category.categoryName}
                                        </strong>
                                    </td>

                                    <td>
                                        <button
                                            className="category-delete-button"
                                            onClick={() =>
                                                handleDeleteCategory(
                                                    category.categoryId
                                                )
                                            }
                                            title="Delete category"
                                        >
                                            <Trash2 size={17} />
                                        </button>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </section>
        </div>
    );
}

export default AdminCategories;
