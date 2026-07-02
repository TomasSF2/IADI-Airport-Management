import React, { useState } from 'react';
import type { FlightDTO } from '../../services/flightService.dto';
import { updateFlightStatus, getFlightById } from '../../services/flightService';
import { FlightStatus } from '../../models/flight.model';

interface FlightCardProps {
    flight: FlightDTO;
    onUpdate: (updatedFlight: FlightDTO) => void;
}

const FlightCard: React.FC<FlightCardProps> = ({ flight, onUpdate }) => {
    const [updating, setUpdating] = useState(false);
    const [refreshing, setRefreshing] = useState(false);

    const handleStatusChange = async (newStatus: FlightStatus) => {
        if (!flight.id) return;
        setUpdating(true);
        try {
            const updated = await updateFlightStatus(flight.id, newStatus);
            onUpdate(updated);
        } catch (err: any) {
            alert(`Failed to update status: ${err.message}`);
        } finally {
            setUpdating(false);
        }
    };

    const handleRefresh = async () => {
        if (!flight.id) return;
        setRefreshing(true);
        try {
            const updated = await getFlightById(flight.id);
            onUpdate(updated);
        } catch (err: any) {
            alert(`Failed to refresh card: ${err.message}`);
        } finally {
            setRefreshing(false);
        }
    };

    const getStatusColor = (status: string) => {
        switch (status) {
            case 'SCHEDULED': return '#2563eb';
            case 'DELAYED': return '#ea580c';
            case 'BOARDING': return '#eab308';
            case 'DEPARTED': return '#9333ea';
            case 'ARRIVED': return '#059669';
            case 'CANCELLED': return '#dc2626';
            default: return '#6b7280';
        }
    };

    return (
        <div style={S.flightCard}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                <div>
                    <span style={S.cardAirlineCode}>{flight.airlineIataCode}</span>
                    <h3 style={S.cardFlightNum}>{flight.flightNumber}</h3>
                </div>
                
                <button 
                    onClick={handleRefresh}
                    style={S.cardRefreshBtn}
                    disabled={refreshing}
                    title="Reload this flight only"
                >
                    {refreshing ? (
                        <span style={S.spinner}>⏳</span>
                    ) : (
                        <svg width="16" height="16" fill="currentColor" viewBox="0 0 16 16">
                            <path fillRule="evenodd" d="M8 3a5 5 0 1 0 4.546 2.914.5.5 0 0 1 .908-.417A6 6 0 1 1 8 2z"/>
                            <path d="M8 4.466V.534a.25.25 0 0 1 .41-.192l2.36 1.966c.12.1.12.284 0 .384L8.41 4.658A.25.25 0 0 1 8 4.466z"/>
                        </svg>
                    )}
                </button>
            </div>

            <div style={S.routeDisplay}>
                <div>
                    <label style={S.routeLabel}>DEPARTS</label>
                    <div style={S.routeCode}>{flight.departureAirportCode}</div>
                    <div style={S.routeTime}>{flight.schedule.plannedDeparture.substring(0,5)}</div>
                </div>
                <div style={S.routeConnector}>✈</div>
                <div>
                    <label style={S.routeLabel}>ARRIVES</label>
                    <div style={S.routeCode}>{flight.arrivalAirportCode}</div>
                    <div style={S.routeTime}>{flight.schedule.plannedArrival.substring(0,5)}</div>
                </div>
            </div>

            <div style={{ margin: '1rem 0' }}>
                <span style={{
                    ...S.statusPill,
                    backgroundColor: getStatusColor(flight.status)
                }}>
                    {flight.status}
                </span>
            </div>

            <div style={S.cardSeparator} />

            <div style={{ marginTop: '0.8rem' }}>
                <label style={S.controlLabel}>Change Status:</label>
                <select 
                    value={flight.status}
                    onChange={(e) => handleStatusChange(e.target.value as FlightStatus)}
                    style={S.statusSelect}
                    disabled={updating}
                >
                    {Object.values(FlightStatus).map(st => (
                        <option key={st} value={st}>{st}</option>
                    ))}
                </select>
            </div>
            
            {updating && <div style={S.cardLoadingBar}>Updating flight...</div>}
        </div>
    );
};

const S: Record<string, React.CSSProperties> = {
    flightCard: {
        backgroundColor: 'var(--color-surface)',
        border: '1px solid var(--color-border)',
        borderRadius: '0.75rem',
        padding: '1.5rem',
        boxShadow: 'var(--shadow)',
        position: 'relative',
        display: 'flex',
        flexDirection: 'column',
        justifyContent: 'space-between',
        transition: 'transform 0.2s, box-shadow 0.2s',
    },
    cardAirlineCode: {
        fontSize: '0.8rem',
        fontWeight: 600,
        color: 'var(--color-text-muted)',
        textTransform: 'uppercase',
    },
    cardFlightNum: {
        fontSize: '1.5rem',
        fontWeight: 700,
        margin: '0.1rem 0 0.5rem 0',
        color: 'var(--text-h)',
    },
    cardRefreshBtn: {
        background: 'none',
        border: 'none',
        color: 'var(--text-h)',
        cursor: 'pointer',
        padding: '0.3rem',
        borderRadius: '50%',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        transition: 'background-color 0.2s, color 0.2s',
    },
    routeDisplay: {
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        margin: '1rem 0',
    },
    routeLabel: {
        fontSize: '0.65rem',
        color: 'var(--color-text-muted)',
        fontWeight: 600,
        display: 'block',
        letterSpacing: '0.05em',
    },
    routeCode: {
        fontSize: '1.4rem',
        fontWeight: 700,
        color: 'var(--text-h)',
    },
    routeTime: {
        fontSize: '0.9rem',
        color: 'var(--color-text-muted)',
        fontWeight: 500,
    },
    routeConnector: {
        fontSize: '1.3rem',
        color: 'var(--color-border)',
    },
    statusPill: {
        color: '#fff',
        fontSize: '0.8rem',
        fontWeight: 700,
        padding: '0.3rem 0.7rem',
        borderRadius: '1rem',
        display: 'inline-block',
    },
    cardSeparator: {
        height: '1px',
        backgroundColor: 'var(--color-border)',
        margin: '0.8rem 0',
    },
    controlLabel: {
        fontSize: '0.8rem',
        fontWeight: 600,
        color: 'var(--color-text-muted)',
        display: 'block',
        marginBottom: '0.3rem',
    },
    statusSelect: {
        width: '100%',
        padding: '0.5rem',
        borderRadius: '0.4rem',
        border: '1px solid var(--color-border)',
        backgroundColor: 'var(--color-surface-2)',
        color: 'var(--color-text)',
        fontSize: '0.9rem',
        fontWeight: 500,
        cursor: 'pointer',
    },
    cardLoadingBar: {
        position: 'absolute',
        bottom: 0,
        left: 0,
        right: 0,
        backgroundColor: 'var(--color-primary-highlight)',
        color: 'var(--color-primary)',
        textAlign: 'center',
        fontSize: '0.75rem',
        padding: '0.1rem 0',
        borderBottomLeftRadius: '0.75rem',
        borderBottomRightRadius: '0.75rem',
    },
    spinner: {
        display: 'inline-block',
        animation: 'spin 1s linear infinite',
    },
};

export default FlightCard;
