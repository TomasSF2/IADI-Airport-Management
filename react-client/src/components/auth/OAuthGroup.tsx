import React from 'react';

interface OAuthProvider {
    id: string;
    label: string;
}

interface OAuthGroupProps {
    providers: readonly OAuthProvider[];
    onSelect: (providerId: string) => void;
    loadingProviderId: string | null;
    disabled: boolean;
}

const OAuthGroup: React.FC<OAuthGroupProps> = ({ providers, onSelect, loadingProviderId, disabled }) => {
    return (
        <div style={S.oauthGroup} role="group" aria-label="Sign in with a provider">
            {providers.map(p => (
                <button
                    key={p.id}
                    type="button"
                    style={S.oauthBtn}
                    disabled={disabled}
                    onClick={() => onSelect(p.id)}
                    onMouseEnter={e => {
                        (e.currentTarget as HTMLButtonElement).style.backgroundColor = 'var(--color-surface-offset, #f3f0ec)';
                        (e.currentTarget as HTMLButtonElement).style.borderColor = 'var(--color-text-faint, #bab9b4)';
                    }}
                    onMouseLeave={e => {
                        (e.currentTarget as HTMLButtonElement).style.backgroundColor = 'var(--color-surface-2, #fbfbf9)';
                        (e.currentTarget as HTMLButtonElement).style.borderColor = 'var(--color-border, #d4d1ca)';
                    }}
                >
                    {loadingProviderId === p.id ? 'Loading…' : p.label}
                </button>
            ))}
        </div>
    );
};

const S: Record<string, React.CSSProperties> = {
    oauthGroup: {
        display: 'flex',
        flexDirection: 'column',
        gap: '0.5rem',
        marginBottom: '1.25rem'
    },
    oauthBtn: {
        width: '100%',
        padding: '0.625rem 1rem',
        fontSize: '0.875rem',
        fontWeight: 500,
        color: 'var(--color-text, #28251d)',
        backgroundColor: 'var(--color-surface-2, #fbfbf9)',
        border: '1px solid var(--color-border, #d4d1ca)',
        borderRadius: '0.5rem',
        cursor: 'pointer',
        outline: 'none',
        transition: 'background 180ms ease, border-color 180ms ease',
    },
};

export default OAuthGroup;
