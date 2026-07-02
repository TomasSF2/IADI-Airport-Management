import React, {useState, useEffect} from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { loginWithCredentials, loginWithOAuth, saveToken, isAuthenticated } from '../services/authService';
import Logo from '../components/ui/Logo';
import OAuthGroup from '../components/auth/OAuthGroup';
import Divider from '../components/ui/Divider';
import InputField from '../components/ui/InputField';

interface FormState {
    username: string;
    password: string;
    remember: boolean;
}

const OAUTH_PROVIDERS = [
    { id: 'google', label: 'Continue with Google' },
    { id: 'github', label: 'Continue with GitHub' },
] as const;

const LoginPage: React.FC = () => {
    const navigate = useNavigate();
    const [searchParams] = useSearchParams();
    const [form, setForm] = useState<FormState>({ username: '', password: '', remember: false });
    const [errors, setErrors] = useState<Partial<Record<keyof FormState, string>>>({});
    const [loading, setLoading] = useState(false);
    const [oauthLoading, setOAuthLoading] = useState<string | null>(null);
    const [globalError, setGlobalError] = useState<string | null>(null);

    useEffect(() => {
        const token = searchParams.get('token');
        if (token) {
            saveToken(token);
            navigate('/dashboard');
        } else if (isAuthenticated()) {
            navigate('/dashboard');
        }
    }, [searchParams, navigate]);

    const validate = (): boolean => {
        const next: typeof errors = {};

        if (!form.username.trim()) {
            next.username = 'Username is required.';
        }

        if (!form.password) {
            next.password = 'Password is required.';
        }

        setErrors(next);
        return Object.keys(next).length === 0;
    };

    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const { name, value, type, checked } = e.target;

        setForm(prev => (
            { ...prev, [name]: type === 'checkbox' ? checked : value })
        );

        if (errors[name as keyof FormState]) {
            setErrors(prev => ({ ...prev, [name]: undefined }));
        }
    };

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        setGlobalError(null);

        if (!validate())
            return;

        setLoading(true);
        try {
            const data = await loginWithCredentials({ 
                username: form.username, 
                password: form.password 
            });
            saveToken(data.token);
            navigate('/dashboard');
        } catch (err: any) {
            setGlobalError(err.message || 'Authentication failed');
        } finally {
            setLoading(false);
        }
    };

    const handleOAuth = (providerId: string) => {
        setOAuthLoading(providerId);
        loginWithOAuth(providerId);
    };

    const busy = loading || !!oauthLoading;

    return (
        <div style={S.root}>
            <div style={S.card} role="main">

                <div style={{ display: 'flex', justifyContent: 'center', width: '100%' }}>
                    <Logo />
                </div>

                <h1 style={S.heading}>Welcome back</h1>
                <p style={S.sub}>Sign in to continue to your dashboard.</p>

                <OAuthGroup 
                    providers={OAUTH_PROVIDERS} 
                    onSelect={handleOAuth} 
                    loadingProviderId={oauthLoading} 
                    disabled={busy} 
                />

                <Divider text="or continue with email" />

                {globalError && (
                    <div style={S.globalError} role="alert">
                        {globalError}
                    </div>
                )}

                <form style={S.form} onSubmit={handleSubmit} noValidate>
                    <InputField
                        id="login-username"
                        name="username"
                        label="Username"
                        placeholder="johndoe"
                        autoComplete="username"
                        value={form.username}
                        onChange={handleChange}
                        error={errors.username}
                    />

                    <InputField
                        id="login-password"
                        name="password"
                        label="Password"
                        type="password"
                        placeholder="••••••••"
                        autoComplete="current-password"
                        value={form.password}
                        onChange={handleChange}
                        error={errors.password}
                        rightLabel={<button type="button" style={S.linkBtn}>Forgot password?</button>}
                    />

                    <label style={S.checkLabel}>
                        <input type="checkbox" name="remember" checked={form.remember} onChange={handleChange} style={S.checkbox} />
                        Keep me signed in
                    </label>

                    <button
                        type="submit"
                        style={S.submitBtn}
                        disabled={busy}
                        aria-busy={loading}
                        onMouseEnter={e => { if (!loading) (e.currentTarget as HTMLButtonElement).style.backgroundColor = 'var(--color-primary-hover, #0c4e54)'; }}
                        onMouseLeave={e => { if (!loading) (e.currentTarget as HTMLButtonElement).style.backgroundColor = 'var(--color-primary, #01696f)'; }}
                    >
                        {loading ? 'Signing in…' : 'Sign in'}
                    </button>
                </form>

                <p style={S.signupRow}>
                    Don&apos;t have an account?{' '}
                    <button type="button" style={S.linkBtn}>Create one</button>
                </p>
            </div>
        </div>
    );
};

const S: Record<string, React.CSSProperties> = {
    root: {
        minHeight: '100dvh',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        backgroundColor: 'var(--color-bg, #f7f6f2)',
        padding: '2rem',
        fontFamily: 'var(--font-body, Inter, sans-serif)',
        color: 'var(--color-text, #28251d)',
        textAlign: 'center',
    },
    card: {
        width: '100%',
        maxWidth: '480px',
        backgroundColor: 'var(--color-surface, #f9f8f5)',
        border: '1px solid var(--color-border, #d4d1ca)',
        borderRadius: '0.75rem',
        padding: '2rem',
        boxShadow: '0 1px 2px rgba(40,37,29,0.06), 0 4px 16px rgba(40,37,29,0.04)',
        textAlign: 'center',
    },
    heading: {
        fontSize: 'clamp(1.5rem, 1.2rem + 1.25vw, 2.25rem)',
        fontWeight: 700,
        lineHeight: 1.15,
        marginBottom: '0.25rem',
        fontFamily: 'var(--font-display, var(--font-body, Inter, sans-serif))',
        color: 'var(--color-text, #28251d)',
    },
    sub: { fontSize: '0.875rem', color: 'var(--color-text-muted, #7a7974)', marginBottom: '1.5rem' },
    globalError: {
        backgroundColor: 'var(--color-error-highlight, #e0ced7)',
        color: 'var(--color-error, #a12c7b)',
        padding: '0.75rem',
        borderRadius: '0.5rem',
        marginBottom: '1rem',
        fontSize: '0.875rem',
        textAlign: 'center',
        border: '1px solid var(--color-error, #a12c7b)',
    },
    form: { display: 'flex', flexDirection: 'column', gap: '1rem' },
    checkLabel: {
        display: 'flex',
        alignItems: 'center',
        gap: '0.5rem',
        fontSize: '0.875rem',
        color: 'var(--color-text-muted, #7a7974)',
        cursor: 'pointer',
    },
    checkbox: { width: '1rem', height: '1rem', accentColor: 'var(--color-primary, #01696f)', cursor: 'pointer' },
    linkBtn: {
        fontSize: '0.875rem',
        color: 'var(--color-primary, #01696f)',
        background: 'none',
        border: 'none',
        cursor: 'pointer',
        padding: 0,
        fontFamily: 'inherit',
        fontWeight: 500,
    },
    submitBtn: {
        width: '100%',
        padding: '0.6875rem 1rem',
        fontSize: '0.9375rem',
        fontWeight: 600,
        backgroundColor: 'var(--color-primary, #01696f)',
        color: '#fff',
        border: 'none',
        borderRadius: '0.5rem',
        cursor: 'pointer',
        marginTop: '0.25rem',
        transition: 'background 180ms ease',
        outline: 'none',
    },
    signupRow: {
        marginTop: '1.25rem',
        textAlign: 'center',
        fontSize: '0.875rem',
        color: 'var(--color-text-muted, #7a7974)',
    },
};

export default LoginPage;
