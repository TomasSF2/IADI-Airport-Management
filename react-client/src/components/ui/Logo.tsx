import React from 'react';

const Logo: React.FC = () => {
    return (
        <div style={S.logo}>
            <span style={S.logoText}>Airport Management System</span>
        </div>
    );
};

const S: Record<string, React.CSSProperties> = {
    logo: {
        display: 'flex',
        alignItems: 'center',
        gap: '0.5rem',
        marginBottom: '1.5rem'
    },
    logoText: {
        fontWeight: 700,
        fontSize: '1rem',
        letterSpacing: '-0.01em'
    },
};

export default Logo;
