import React from 'react';

interface InputFieldProps {
    id: string;
    label: string;
    type?: string;
    name: string;
    value: string;
    placeholder?: string;
    autoComplete?: string;
    error?: string;
    onChange: (e: React.ChangeEvent<HTMLInputElement>) => void;
    rightLabel?: React.ReactNode;
}

const InputField: React.FC<InputFieldProps> = ({
    id, label, type = 'text', name, value, placeholder, autoComplete, error, onChange, rightLabel
}) => {
    const applyFocus = (el: HTMLInputElement, hasError: boolean, focused: boolean) => {
        if (hasError) return;
        el.style.borderColor = focused ? 'var(--color-primary, #01696f)' : 'var(--color-border, #d4d1ca)';
        el.style.boxShadow = focused ? '0 0 0 3px var(--color-primary-highlight, #cedcd8)' : 'none';
    };

    return (
        <div style={S.field}>
            <div style={S.row}>
                <label htmlFor={id} style={S.label}>{label}</label>
                {rightLabel}
            </div>
            <input
                id={id}
                name={name}
                type={type}
                autoComplete={autoComplete}
                placeholder={placeholder}
                value={value}
                onChange={onChange}
                aria-invalid={!!error}
                aria-describedby={error ? `${id}-error` : undefined}
                style={{ ...S.input, ...(error ? S.inputErr : {}) }}
                onFocus={e => applyFocus(e.target, !!error, true)}
                onBlur={e => applyFocus(e.target, !!error, false)}
            />
            {error && <span id={`${id}-error`} style={S.errMsg} role="alert">{error}</span>}
        </div>
    );
};

const S: Record<string, React.CSSProperties> = {
    field: { display: 'flex', flexDirection: 'column', gap: '0.375rem' },
    label: { fontSize: '0.875rem', fontWeight: 500 },
    row: { display: 'flex', alignItems: 'center', justifyContent: 'space-between' },
    input: {
        width: '100%',
        padding: '0.625rem 0.75rem',
        fontSize: '0.9375rem',
        color: 'var(--color-text, #28251d)',
        backgroundColor: 'var(--color-surface-2, #fbfbf9)',
        border: '1px solid var(--color-border, #d4d1ca)',
        borderRadius: '0.5rem',
        outline: 'none',
        boxSizing: 'border-box' as const,
        transition: 'border-color 180ms ease, box-shadow 180ms ease',
    },
    inputErr: {
        borderColor: 'var(--color-error, #a12c7b)',
        boxShadow: '0 0 0 3px var(--color-error-highlight, #e0ced7)',
    },
    errMsg: { fontSize: '0.8125rem', color: 'var(--color-error, #a12c7b)' },
};

export default InputField;
