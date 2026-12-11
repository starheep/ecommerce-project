import {
    ArrowRight,
    ArrowUpRight,
    Truck,
    ShieldCheck,
    Headphones,
    RefreshCcw,
} from "lucide-react";
import { Link } from "react-router-dom";
import "./Home.css";

const categories = [
    { name: "Electronics", image: "photo-1498049794561-7780e7231661" },
    { name: "Fashion", image: "photo-1445205170230-053b83016050" },
    { name: "Home & Living", image: "photo-1600210492486-724fe5c67fb0" },
    { name: "Accessories", image: "photo-1523275335684-37898b6baf30" },
];

const products = [
    {
        name: "Minimal Wireless Headphones",
        category: "Electronics",
        price: 2499,
        oldPrice: 3499,
        image: "photo-1505740420928-5e560c06d30e",
        tag: "BESTSELLER",
    },
    {
        name: "Classic Everyday Watch",
        category: "Accessories",
        price: 1899,
        oldPrice: 2499,
        image: "photo-1523275335684-37898b6baf30",
        tag: "NEW",
    },
    {
        name: "Premium Running Shoes",
        category: "Fashion",
        price: 3299,
        oldPrice: 4299,
        image: "photo-1542291026-7eec264c27ff",
        tag: "POPULAR",
    },
    {
        name: "Modern Backpack",
        category: "Accessories",
        price: 1599,
        oldPrice: 2199,
        image: "photo-1553062407-98eeb64c6a62",
        tag: "TRENDING",
    },
];

const imageUrl = (id: string) =>
    `https://images.unsplash.com/${id}?auto=format&fit=crop&w=900&q=85`;

function Home() {
    return (
        <main className="home-page">
            <section className="hero">
                <div className="hero-content">
                    <span className="eyebrow">THE NEW COLLECTION — 2026</span>
                    <h1>
                        Discover a better
                        <br />
                        way to <span>shop.</span>
                    </h1>
                    <p>
                        Thoughtfully selected products for your everyday life.
                        Find your next favourite thing at Shopora.
                    </p>

                    <div className="hero-buttons">
                        <Link to="/products" className="primary-button">
                            Explore Collection <ArrowRight size={18} />
                        </Link>
                        <a href="#categories" className="secondary-button">
                            Browse Categories
                        </a>
                    </div>

                    <div className="hero-note">
                        <span>01</span>
                        <span className="note-line"></span>
                        <span>QUALITY MEETS SIMPLICITY</span>
                    </div>
                </div>

                <div className="hero-image">
                    <img
                        src={imageUrl("photo-1441986300917-64674bd600d8")}
                        alt="Minimal modern retail store"
                    />
                    <div className="hero-floating-card">
                        <span>CURATED FOR YOU</span>
                        <strong>Everyday essentials.</strong>
                        <ArrowUpRight size={20} />
                    </div>
                </div>
            </section>

            <section className="benefits">
                <div><Truck /><span>Free shipping above ₹999</span></div>
                <div><ShieldCheck /><span>Secure checkout</span></div>
                <div><Headphones /><span>Dedicated support</span></div>
                <div><RefreshCcw /><span>Easy returns</span></div>
            </section>

            <section className="category-section" id="categories">
                <div className="section-heading">
                    <div>
                        <span className="eyebrow">EXPLORE OUR WORLD</span>
                        <h2>Shop by category</h2>
                    </div>
                    <Link to="/products" className="text-link">
                        View all <ArrowRight size={17} />
                    </Link>
                </div>

                <div className="category-grid">
                    {categories.map((category) => (
                        <Link to="/products" className="category-card" key={category.name}>
                            <img src={imageUrl(category.image)} alt={category.name} />
                            <div className="category-overlay">
                                <h3>{category.name}</h3>
                                <ArrowUpRight size={21} />
                            </div>
                        </Link>
                    ))}
                </div>
            </section>

            <section className="products-section">
                <div className="section-heading">
                    <div>
                        <span className="eyebrow">HANDPICKED FOR YOU</span>
                        <h2>Featured products</h2>
                    </div>
                    <Link to="/products" className="text-link">
                        Shop all products <ArrowRight size={17} />
                    </Link>
                </div>

                <div className="product-grid">
                    {products.map((product) => (
                        <article className="product-card" key={product.name}>
                            <div className="product-image">
                                <img src={imageUrl(product.image)} alt={product.name} />
                                <span className="product-tag">{product.tag}</span>
                                <button className="quick-view" aria-label={`View ${product.name}`}>
                                    <ArrowUpRight size={18} />
                                </button>
                            </div>
                            <div className="product-info">
                                <span>{product.category}</span>
                                <h3>{product.name}</h3>
                                <div className="product-price">
                                    <strong>₹{product.price.toLocaleString("en-IN")}</strong>
                                    <del>₹{product.oldPrice.toLocaleString("en-IN")}</del>
                                </div>
                            </div>
                        </article>
                    ))}
                </div>
            </section>

            <section className="promo-section">
                <div>
                    <span className="eyebrow">A LITTLE SOMETHING EXTRA</span>
                    <h2>Good finds.<br />Better prices.</h2>
                    <p>Discover selected essentials at prices you'll love.</p>
                    <Link to="/products" className="primary-button">
                        Explore deals <ArrowRight size={18} />
                    </Link>
                </div>
                <div className="promo-image">
                    <img
                        src={imageUrl("photo-1441984904996-e0b6ba687e04")}
                        alt="Shopping collection"
                    />
                </div>
            </section>
        </main>
    );
}

export default Home;
