import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { ArrowRight, LockKeyhole, Mail, UserRound } from "lucide-react";
import { useAuth } from "../context/AuthContext";
import "./Signup.css";

function Signup() {
    const { signup } = useAuth();
    const navigate = useNavigate();

    const [username, setUsername] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [confirmPassword, setConfirmPassword] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        setError("");

        if (password !== confirmPassword) {
            setError("Passwords do not match.");
            return;
        }

        if (password.length < 8) {
            setError("Password must contain at least 8 characters.");
            return;
        }

        setLoading(true);

        try {
            await signup({ username, email, password });
            navigate("/login", {
                state: { message: "Account created successfully. Please sign in." },
            });
        } catch (err: any) {
            setError(
                err.response?.data?.message ||
                err.response?.data?.error ||
                "Registration failed. Please try again."
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <main className="auth-page">
            <section className="auth-card">
                <div className="auth-heading">
                    <span className="auth-eyebrow">JOIN SHOPORA</span>
                    <h1>Create your account.</h1>
                    <p>Sign up to discover products and enjoy a better shopping experience.</p>
                </div>

                <form onSubmit={handleSubmit} className="auth-form">
                    <label htmlFor="username">Username</label>
                    <div className="auth-input-wrapper">
                        <UserRound size={19} />
                        <input
                            id="username"
                            type="text"
                            placeholder="Choose a username"
                            value={username}
                            onChange={(e) => setUsername(e.target.value)}
                            required
                        />
                    </div>

                    <label htmlFor="email">Email address</label>
                    <div className="auth-input-wrapper">
                        <Mail size={19} />
                        <input
                            id="email"
                            type="email"
                            placeholder="Enter your email"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            required
                        />
                    </div>

                    <label htmlFor="password">Password</label>
                    <div className="auth-input-wrapper">
                        <LockKeyhole size={19} />
                        <input
                            id="password"
                            type="password"
                            placeholder="Create a password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            minLength={8}
                            maxLength={100}
                            required
                        />
                    </div>

                    <label htmlFor="confirmPassword">Confirm password</label>
                    <div className="auth-input-wrapper">
                        <LockKeyhole size={19} />
                        <input
                            id="confirmPassword"
                            type="password"
                            placeholder="Confirm your password"
                            value={confirmPassword}
                            onChange={(e) => setConfirmPassword(e.target.value)}
                            required
                        />
                    </div>

                    {error && <p className="auth-error">{error}</p>}

                    <button type="submit" className="auth-submit" disabled={loading}>
                        {loading ? "Creating account..." : "Create Account"}
                        {!loading && <ArrowRight size={18} />}
                    </button>
                </form>

                <p className="auth-footer">
                    Already have an account? <Link to="/login">Sign in</Link>
                </p>
            </section>

            <div className="auth-side">
                <span>SHOPORA</span>
                <h2>Find what you love.<br />Make it yours.</h2>
                <p>Your next favourite thing is just around the corner.</p>
            </div>
        </main>
    );
}

export default Signup;

