import React from 'react';

interface DividerProps {
    text: string;
}

const Divider: React.FC<DividerProps> = ({ text }) => {
    return (
        <div style={S.divider} aria-hidden="true">
            <span style={S.dividerLine} />
            {text}
            <span style={S.dividerLine} />
        </div>
    );
};

const S: Record<string, React.CSSProperties> = {
    divider: {
        display: 'flex',
        alignItems: 'center',
        gap: '0.75rem',
        marginBottom: '1.25rem',
        color: 'var(--color-text-faint, #bab9b4)',
        fontSize: '0.75rem',
        letterSpacing: '0.04em',
        textTransform: 'uppercase',
    },
    dividerLine: { flex: 1, height: '1px', backgroundColor: 'var(--color-divider, #dcd9d5)' },
};

export default Divider;
