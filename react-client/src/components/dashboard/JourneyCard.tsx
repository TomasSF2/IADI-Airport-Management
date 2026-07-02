import React, { useState } from 'react';
import type { JourneyDTO } from '../../services/journeyService.dto';
import { getJourneyById } from '../../services/journeyService';
import { JourneyStatus } from '../../models/journey.model';

interface JourneyCardProps {
    journey: JourneyDTO;
}

const JourneyCard: React.FC<JourneyCardProps> = ({ journey: initialJourney }) => {
    const [journey, setJourney] = useState<JourneyDTO>(initialJourney);
    const [refreshing, setRefreshing] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [lastRefreshed, setLastRefreshed] = useState<Date | null>(null);

    const handleRefresh = async () => {
        setRefreshing(true);
        setError(null);
        try {
            const updated = await getJourneyById(journey.id);
            setJourney(updated);
            setLastRefreshed(new Date());
        } catch (err: any) {
            setError(err?.message || 'Failed to refresh this journey');
        } finally {
            setRefreshing(false);
        }
    };

    return (
        <div style={{ ...S.card, opacity: refreshing ? 0.6 : 1 }}>
            <div style={S.header}>
                <div>
                    <h3 style={S.flightNumber}>
                        {journey.flightNumber ?? 'Flight (no number)'}
                    </h3>
                    <span style={{ ...S.badge, ...statusBadgeStyle(journey.status) }}>
                        {journey.status}
                    </span>
                </div>

                <button
                    type="button"
                    onClick={handleRefresh}
                    disabled={refreshing}
                    style={{ ...S.refreshButton, ...(refreshing ? S.refreshButtonDisabled : {}) }}
                    aria-label={`Refresh journey ${journey.flightNumber ?? journey.id}`}
                >
                    {refreshing ? 'Refreshing…' : '↻ Refresh'}
                </button>
            </div>

            <div style={S.grid}>
                <div style={S.field}>
                    <label style={S.label}>Travel Date</label>
                    <div style={S.value}>{journey.travelDate}</div>
                </div>
                <div style={S.field}>
                    <label style={S.label}>Created At</label>
                    <div style={S.value}>{formatDateTime(journey.createdAt)}</div>
                </div>
                <div style={S.field}>
                    <label style={S.label}>Booking ID</label>
                    <div style={S.valueMono}>{journey.bookingId}</div>
                </div>
                <div style={S.field}>
                    <label style={S.label}>Flight ID</label>
                    <div style={S.valueMono}>{journey.flightId}</div>
                </div>
            </div>

            <div>
                <label style={S.label}>Journey History</label>
                {journey.history && journey.history.length > 0 ? (
                    <ul style={S.historyList}>
                        {journey.history.map((entry, index) => (
                            <li key={entry.id ?? index} style={S.historyItem}>
                                <span style={{ ...S.badgeSmall, ...statusBadgeStyle(entry.stateReached) }}>
                                    {entry.stateReached}
                                </span>
                                <span style={S.historyTime}>{formatDateTime(entry.timestamp)}</span>
                            </li>
                        ))}
                    </ul>
                ) : (
                    <p style={S.historyEmpty}>No journey history available.</p>
                )}
            </div>

            {error && <div style={S.error}>{error}</div>}

            {lastRefreshed && !error && (
                <div style={S.timestamp}>
                    Last refreshed at {lastRefreshed.toLocaleTimeString()}
                </div>
            )}
        </div>
    );
};

const formatDateTime = (value: string): string => {
    if (!value) return '—';
    const date = new Date(value);
    if (isNaN(date.getTime())) return value;
    const pad = (n: number) => String(n).padStart(2, '0');
    return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ` +
        `${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`;
};

const statusBadgeStyle = (status: JourneyStatus): React.CSSProperties => {
    switch (status) {
        case JourneyStatus.COMPLETED:
            return { backgroundColor: '#198754', color: '#fff' };
        case JourneyStatus.CANCELLED:
            return { backgroundColor: '#dc3545', color: '#fff' };
        case JourneyStatus.IN_FLIGHT:
            return { backgroundColor: '#0d6efd', color: '#fff' };
        case JourneyStatus.ARRIVED:
            return { backgroundColor: '#0dcaf0', color: '#212529' };
        case JourneyStatus.CHECKED_IN:
            return { backgroundColor: '#ffc107', color: '#212529' };
        case JourneyStatus.BAGGAGE_DROPPED:
            return { backgroundColor: '#6c757d', color: '#fff' };
        default: // BOOKED and any unknown status
            return { backgroundColor: '#e2e3e5', color: '#41464b' };
    }
};

const S: Record<string, React.CSSProperties> = {
    card: {
        backgroundColor: 'var(--color-surface-2)',
        border: '1px solid var(--color-border)',
        borderRadius: '0.75rem',
        padding: '1.5rem',
        boxShadow: 'var(--shadow)',
        transition: 'opacity 0.15s ease',
        display: 'flex',
        flexDirection: 'column',
        gap: '1rem',
    },
    header: {
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'flex-start',
        gap: '1rem',
    },
    flightNumber: {
        margin: '0 0 0.5rem 0',
        fontSize: '1.25rem',
        fontWeight: 600,
        color: 'var(--color-text, #28251d)',
    },
    badge: {
        display: 'inline-block',
        padding: '0.2rem 0.6rem',
        borderRadius: '1rem',
        fontSize: '0.75rem',
        fontWeight: 600,
        letterSpacing: '0.03em',
    },
    badgeSmall: {
        display: 'inline-block',
        padding: '0.1rem 0.5rem',
        borderRadius: '1rem',
        fontSize: '0.7rem',
        fontWeight: 600,
    },
    refreshButton: {
        padding: '0.45rem 0.9rem',
        backgroundColor: 'var(--color-primary, #01696f)',
        color: '#fff',
        border: 'none',
        borderRadius: '0.4rem',
        cursor: 'pointer',
        fontWeight: 600,
        fontSize: '0.85rem',
        whiteSpace: 'nowrap',
    },
    refreshButtonDisabled: {
        backgroundColor: 'var(--color-text-faint, #bab9b4)',
        cursor: 'not-allowed',
    },
    grid: {
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fill, minmax(150px, 1fr))',
        gap: '1rem',
    },
    field: {
        display: 'flex',
        flexDirection: 'column',
        gap: '0.25rem',
    },
    label: {
        fontSize: '0.7rem',
        fontWeight: 600,
        textTransform: 'uppercase',
        letterSpacing: '0.05em',
        color: 'var(--color-text-muted, #7a7974)',
    },
    value: {
        fontSize: '0.95rem',
        color: 'var(--color-text, #28251d)',
        fontWeight: 500,
    },
    valueMono: {
        fontSize: '0.8rem',
        color: 'var(--color-text, #28251d)',
        fontFamily: 'var(--mono, ui-monospace, Consolas, monospace)',
        wordBreak: 'break-all',
    },
    historyList: {
        listStyle: 'none',
        margin: '0.5rem 0 0 0',
        padding: 0,
        display: 'flex',
        flexDirection: 'column',
        gap: '0.4rem',
    },
    historyItem: {
        display: 'flex',
        alignItems: 'center',
        gap: '0.6rem',
    },
    historyTime: {
        fontSize: '0.8rem',
        color: 'var(--color-text-muted, #7a7974)',
    },
    historyEmpty: {
        margin: '0.5rem 0 0 0',
        fontSize: '0.85rem',
        color: 'var(--color-text-muted, #7a7974)',
        fontStyle: 'italic',
    },
    error: {
        padding: '0.6rem 0.8rem',
        backgroundColor: 'var(--color-error-highlight, #e0ced7)',
        color: 'var(--color-error, #a12c7b)',
        borderRadius: '0.4rem',
        fontSize: '0.85rem',
    },
    timestamp: {
        fontSize: '0.75rem',
        color: 'var(--color-text-muted, #7a7974)',
        fontStyle: 'italic',
    },
};

export default JourneyCard;
