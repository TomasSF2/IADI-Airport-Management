import React from 'react';
import type { Passenger } from '../../models/passenger.model';

interface PassengerInfoCardProps {
    passenger: Passenger;
}

const PassengerInfoCard: React.FC<PassengerInfoCardProps> = ({ passenger }) => {
    return (
        <div style={S.card}>
            <h3 style={S.title}>Personal Information</h3>

            <div style={S.grid}>
                <div style={S.field}>
                    <label style={S.label}>Full Name</label>
                    <div style={S.value}>{passenger.name}</div>
                </div>

                <div style={S.field}>
                    <label style={S.label}>Email Address</label>
                    <div style={S.value}>{passenger.email}</div>
                </div>

                <div style={S.field}>
                    <label style={S.label}>Username</label>
                    <div style={S.value}>{passenger.username}</div>
                </div>

                <div style={S.field}>
                    <label style={S.label}>Passenger ID</label>
                    <div style={S.value}>{passenger.id}</div>
                </div>
            </div>
        </div>
    );
};

const S: Record<string, React.CSSProperties> = {
    card: {
        backgroundColor: 'var(--color-surface, #f9f8f5)',
        border: '1px solid var(--color-border, #d4d1ca)',
        borderRadius: '0.75rem',
        padding: '1.5rem',
        boxShadow: '0 1px 2px rgba(0,0,0,0.05)',
        marginBottom: '2rem',
    },
    title: {
        margin: '0 0 1.25rem 0',
        fontSize: '1.25rem',
        fontWeight: 600,
        color: 'var(--color-text, #28251d)',
    },
    grid: {
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fill, minmax(250px, 1fr))',
        gap: '1.5rem',
    },
    field: {
        display: 'flex',
        flexDirection: 'column',
        gap: '0.25rem',
    },
    label: {
        fontSize: '0.75rem',
        fontWeight: 600,
        textTransform: 'uppercase',
        letterSpacing: '0.05em',
        color: 'var(--color-text-muted, #7a7974)',
    },
    value: {
        fontSize: '1rem',
        color: 'var(--color-text, #28251d)',
        fontWeight: 500,
    },
};

export default PassengerInfoCard;
