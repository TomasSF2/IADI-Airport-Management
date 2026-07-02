import React, { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { logout, isAuthenticated, hasRole, getClaims } from '../services/authService';
import PassengerDashboard from '../components/dashboard/PassengerDashboard';
import AirportAdminDashboard from '../components/dashboard/AirportAdminDashboard';
import CheckinAgentDashboard from '../components/dashboard/CheckinAgentDashboard';
import AirlineRepDashboard from '../components/dashboard/AirlineRepDashboard';
import BaggageHandlerDashboard from '../components/dashboard/BaggageHandlerDashboard';

const DashboardPage: React.FC = () => {
    const navigate = useNavigate();
    const claims = getClaims();

    // Roles checking
    const isPassenger = hasRole('ROLE_PASSENGER');
    const isAdmin = hasRole('ROLE_AIRPORT_ADMIN');
    const isCheckinAgent = hasRole('ROLE_CHECKIN_AGENT');
    const isAirlineRep = hasRole('ROLE_AIRLINE_REPRESENTATIVE');
    const isBaggageHandler = hasRole('ROLE_BAGGAGE_HANDLER');

    useEffect(() => {
        if (!isAuthenticated()) {
            navigate('/login');
        }
    }, [navigate]);

    const handleLogout = () => {
        logout();
    };

    return (
        <div style={{ padding: '2rem 3rem', minHeight: '100vh', backgroundColor: 'var(--bg)', fontFamily: 'var(--sans)' }}>

            <div style={S.headerContainer}>
                <div>
                    <h1 style={S.mainTitle}>Airport Management System</h1>
                    <div style={S.profileBadge}>
                        <span style={S.usernameText}>{claims?.sub}</span>
                        <span style={S.roleBadge}>
                            {isPassenger ? 'Passenger' :
                             isAdmin ? 'Airport Administrator' :
                             isCheckinAgent ? 'Check-in Agent' :
                             isAirlineRep ? 'Airline Representative' :
                             isBaggageHandler ? 'Baggage Handler' : 'Staff'}
                        </span>
                    </div>
                </div>
                <button onClick={handleLogout} style={S.logoutBtn}>
                    Logout
                </button>
            </div>

            {/* --- 1. PASSENGER VIEW --- */}
            {isPassenger && claims?.passengerId && (
                <PassengerDashboard passengerId={claims.passengerId} />
            )}

            {/* --- 2. AIRPORT ADMINISTRATOR DASHBOARD --- */}
            {isAdmin && <AirportAdminDashboard />}

            {/* --- 3. CHECK-IN AGENT DASHBOARD --- */}
            {isCheckinAgent && <CheckinAgentDashboard />}

            {/* --- 4. AIRLINE REPRESENTATIVE DASHBOARD --- */}
            {isAirlineRep && (
                <AirlineRepDashboard />
            )}

            {/* --- 5. BAGGAGE HANDLER DASHBOARD --- */}
            {isBaggageHandler && <BaggageHandlerDashboard />}
        </div>
    );
};

const S: Record<string, React.CSSProperties> = {
    headerContainer: {
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        borderBottom: '2px solid var(--border)',
        paddingBottom: '1.5rem',
        marginBottom: '2rem',
    },
    mainTitle: {
        fontSize: '2.5rem',
        fontWeight: 700,
        margin: 0,
        color: 'var(--text-h)',
    },
    profileBadge: {
        display: 'flex',
        alignItems: 'center',
        gap: '0.8rem',
        marginTop: '0.5rem',
    },
    usernameText: {
        fontSize: '1rem',
        fontWeight: 600,
        color: 'var(--text-h)',
    },
    roleBadge: {
        backgroundColor: 'var(--accent-bg)',
        color: 'var(--accent)',
        border: '1px solid var(--accent-border)',
        fontSize: '0.8rem',
        padding: '0.2rem 0.6rem',
        borderRadius: '1rem',
        fontWeight: 600,
    },
    logoutBtn: {
        backgroundColor: 'var(--color-error, #dc3545)',
        color: '#fff',
        border: 'none',
        padding: '0.6rem 1.4rem',
        borderRadius: '0.5rem',
        fontSize: '0.95rem',
        fontWeight: 600,
        cursor: 'pointer',
    },
};

export default DashboardPage;
