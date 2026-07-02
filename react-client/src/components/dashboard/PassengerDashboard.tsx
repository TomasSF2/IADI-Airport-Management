import React, { useEffect, useState } from 'react';
import { getPassengerById } from '../../services/passengerService';
import { getMyJourneys } from '../../services/journeyService';
import type { Passenger } from '../../models/passenger.model';
import type { JourneyDTO } from '../../services/journeyService.dto';
import PassengerInfoCard from './PassengerInfoCard';
import PassengerBaggageTracker from './PassengerBaggageTracker';
import JourneyCard from './JourneyCard';

interface PassengerDashboardProps {
    passengerId: string;
}

const PassengerDashboard: React.FC<PassengerDashboardProps> = ({ passengerId }) => {
    const [passenger, setPassenger] = useState<Passenger | null>(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const [journeys, setJourneys] = useState<JourneyDTO[]>([]);
    const [journeysLoading, setJourneysLoading] = useState(false);
    const [journeysError, setJourneysError] = useState<string | null>(null);

    const loadPassengerData = async (id: string) => {
        setLoading(true);
        setError(null);
        try {
            const data = await getPassengerById(id);
            setPassenger(data);
        } catch (err: any) {
            setError(err.message || 'Failed to load passenger data');
        } finally {
            setLoading(false);
        }
    };

    const loadJourneys = async () => {
        setJourneysLoading(true);
        setJourneysError(null);
        try {
            const data = await getMyJourneys();
            setJourneys(data);
        } catch (err: any) {
            setJourneysError(err.message || 'Failed to load journeys');
        } finally {
            setJourneysLoading(false);
        }
    };

    useEffect(() => {
        if (passengerId) {
            loadPassengerData(passengerId);
            loadJourneys();
        }
    }, [passengerId]);

    return (
        <section style={S.section}>
            <h2 style={S.sectionTitle}>Passenger Overview</h2>

            {error && (
                <div style={S.errorBox}>
                    <p style={{ margin: 0, fontWeight: 600 }}>Error loading profile:</p>
                    <span>{error}</span>
                </div>
            )}

            {loading ? (
                <div style={S.loadingPlaceholder}>Loading passenger data...</div>
            ) : passenger ? (
                <PassengerInfoCard passenger={passenger} />
            ) : (
                <p style={{ color: 'var(--color-text-muted)' }}>Passenger info card could not be loaded.</p>
            )}

            {/* Baggage Claim live tracker card */}
            {passengerId && (
                <PassengerBaggageTracker passengerId={passengerId} journeys={journeys} />
            )}

            <div style={S.card}>
                <h2 style={S.sectionTitle}>Your Journeys</h2>

                {journeysError && (
                    <div style={S.errorBox}>
                        <p style={{ margin: 0, fontWeight: 600 }}>Error loading journeys:</p>
                        <span>{journeysError}</span>
                    </div>
                )}

                {journeysLoading ? (
                    <div style={S.loadingPlaceholder}>Loading journeys...</div>
                ) : journeys.length > 0 ? (
                    <div style={S.gridContainer}>
                        {journeys.map((journey) => (
                            <JourneyCard key={journey.id} journey={journey} />
                        ))}
                    </div>
                ) : (
                    <p style={{ color: 'var(--color-text-muted)', fontStyle: 'italic' }}>
                        You don't have any journeys yet.
                    </p>
                )}
            </div>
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
    card: {
        backgroundColor: 'var(--color-surface)',
        border: '1px solid var(--color-border)',
        borderRadius: '0.75rem',
        padding: '1.5rem',
        boxShadow: 'var(--shadow)',
        marginTop: '2.5rem',
    },
    gridContainer: {
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fill, minmax(360px, 1fr))',
        gap: '1.5rem',
    },
    loadingPlaceholder: {
        fontSize: '1.1rem',
        color: 'var(--color-text-muted)',
        fontStyle: 'italic',
        margin: '1.5rem 0',
    },
    errorBox: {
        backgroundColor: 'var(--color-error-highlight)',
        color: 'var(--color-error)',
        border: '1px solid var(--color-error)',
        borderRadius: '0.5rem',
        padding: '1rem',
        marginBottom: '1.5rem',
    },
};

export default PassengerDashboard;
