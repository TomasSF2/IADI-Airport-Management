import React, { useEffect, useState } from 'react';
import { getAllFlights } from '../../services/flightService';
import type { FlightDTO } from '../../services/flightService.dto';
import FlightCard from './FlightCard';

const AirportAdminDashboard: React.FC = () => {
    const [flights, setFlights] = useState<FlightDTO[]>([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const loadFlights = async () => {
        setLoading(true);
        setError(null);
        try {
            const all = await getAllFlights();
            setFlights(all);
        } catch (err: any) {
            setError(err.message || 'Failed to fetch flight list.');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadFlights();
    }, []);

    const handleFlightCardUpdate = (updatedFlight: FlightDTO) => {
        setFlights(prev => prev.map(f => f.id === updatedFlight.id ? updatedFlight : f));
    };

    return (
        <section style={S.section}>
            {error && (
                <div style={S.errorBox}>
                    <p style={{ margin: 0, fontWeight: 600 }}>Error encountered:</p>
                    <span style={{ fontSize: '0.9rem' }}>{error}</span>
                </div>
            )}

            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
                <h2 style={S.sectionTitle}>System-wide Flights Operational Center</h2>
                <button 
                    onClick={loadFlights}
                    style={S.refreshAllBtn}
                    disabled={loading}
                >
                    {loading ? 'Refreshing...' : 'Refresh All Cards'}
                </button>
            </div>

            {loading && flights.length === 0 ? (
                <div style={S.loadingPlaceholder}>Loading flight details...</div>
            ) : (
                <div style={S.gridContainer}>
                    {flights.map(flight => (
                        <FlightCard 
                            key={flight.id} 
                            flight={flight} 
                            onUpdate={handleFlightCardUpdate} 
                        />
                    ))}
                    {flights.length === 0 && !loading && (
                        <p style={{ color: 'var(--color-text-muted)' }}>No system flights found.</p>
                    )}
                </div>
            )}
        </section>
    );
};

const S: Record<string, React.CSSProperties> = {
    section: {
        marginBottom: '3rem',
    },
    sectionTitle: {
        fontSize: '1.6rem',
        fontWeight: 600,
        color: 'var(--text-h)',
        margin: '0 0 1.5rem 0',
    },
    refreshAllBtn: {
        backgroundColor: 'var(--color-primary)',
        color: '#fff',
        border: 'none',
        borderRadius: '0.5rem',
        padding: '0.6rem 1.2rem',
        fontWeight: 600,
        cursor: 'pointer',
        fontSize: '0.9rem',
    },
    gridContainer: {
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fill, minmax(320px, 1fr))',
        gap: '1.5rem',
    },
    loadingPlaceholder: {
        fontSize: '1.1rem',
        color: 'var(--color-text-muted)',
        fontStyle: 'italic',
        margin: '2rem 0',
    },
    errorBox: {
        backgroundColor: 'var(--color-error-highlight)',
        color: 'var(--color-error)',
        border: '1px solid var(--color-error)',
        borderRadius: '0.5rem',
        padding: '1rem',
        marginBottom: '2rem',
    },
};

export default AirportAdminDashboard;
