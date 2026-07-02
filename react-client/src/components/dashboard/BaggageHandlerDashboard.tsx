import React, { useState } from 'react';
import { getClaims as getBaggageClaims, updateBaggageItemStatus } from '../../services/baggageService';
import type { BaggageClaimDTO } from '../../services/baggageService.dto.ts';
import type {ItemStatus} from "../../models/baggage.model.ts";

const displayStatus = (status: ItemStatus): string => (status === 'CLAIMED' ? 'COLLECTED' : status);

interface BaggageSearchFormProps {
    onSearch: (params: { passengerId: string; bookingId: string; flightId: string }) => void;
}

const BaggageSearchForm: React.FC<BaggageSearchFormProps> = ({ onSearch }) => {
    const [passengerId, setPassengerId] = useState('');
    const [bookingId, setBookingId] = useState('');
    const [flightId, setFlightId] = useState('');

    const handleSubmit = (e: React.SubmitEvent<HTMLFormElement>) => {
        e.preventDefault();
        onSearch({ passengerId, bookingId, flightId });
    };

    return (
        <div style={S.dashboardBox}>

            <h3 style={S.boxTitle}>Search Baggage Claims</h3>
            <form onSubmit={handleSubmit} style={S.searchForm}>
                <div style={S.formGroup}>
                    <label style={S.label}>Passenger ID (UUID)</label>
                    <input
                        type="text"
                        value={passengerId}
                        onChange={(e) => setPassengerId(e.target.value)}
                        placeholder="Passenger ID"
                        style={S.inputText}
                    />
                </div>

                <div style={S.formGroup}>
                    <label style={S.label}>Booking ID (UUID)</label>
                    <input
                        type="text"
                        value={bookingId}
                        onChange={(e) => setBookingId(e.target.value)}
                        placeholder="Booking ID"
                        style={S.inputText}
                    />
                </div>

                <div style={S.formGroup}>
                    <label style={S.label}>Flight ID (UUID)</label>
                    <input
                        type="text"
                        value={flightId}
                        onChange={(e) => setFlightId(e.target.value)}
                        placeholder="Flight ID"
                        style={S.inputText}
                    />
                </div>

                <button type="submit" style={S.primaryBtn}>Search Baggage Claims</button>
            </form>
        </div>
    );
};

interface BaggageClaimsListProps {
    claims: BaggageClaimDTO[];
    onSelectClaim: (claim: BaggageClaimDTO) => void;
    loading: boolean;
}

const BaggageClaimsList: React.FC<BaggageClaimsListProps> = ({ claims, onSelectClaim, loading }) => {
    return (
        <div style={S.dashboardBox}>
            <h3 style={S.boxTitle}>Baggage Claims Found</h3>

            <div style={S.tableWrapper}>
                <table style={S.table}>
                    <thead>
                    <tr>
                        <th>Claim ID</th>
                        <th>Booking ID</th>
                        <th>Receipt Issued</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    {claims.map(c => (
                        <tr key={c.id}>
                            <td>{c.id}</td>
                            <td>{c.bookingId}</td>
                            <td>{c.receiptIssued ? '✅ Yes' : '❌ No'}</td>
                            <td>
                                <button
                                    onClick={() => onSelectClaim(c)}
                                    style={S.actionBtn}
                                >
                                    Manage Items
                                </button>
                            </td>
                        </tr>
                    ))}
                    {claims.length === 0 && !loading && (
                        <tr>
                            <td colSpan={4} style={{ textAlign: 'center', color: 'var(--color-text-muted)' }}>
                                Perform a search to check baggage items.
                            </td>
                        </tr>
                    )}
                    </tbody>
                </table>
            </div>
        </div>
    );
};

interface BaggageItemsManagerProps {
    claim: BaggageClaimDTO;
    onClose: () => void;
    onUpdateStatus: (itemId: string, status: ItemStatus) => void;
    updatingBaggageId: string | null;
}

const BaggageItemsManager: React.FC<BaggageItemsManagerProps> = ({
    claim,
    onClose,
    onUpdateStatus,
    updatingBaggageId
}) => {
    return (
        <div style={{ ...S.infoCard, marginTop: '2rem' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '1rem' }}>
                <h3 style={{ ...S.boxTitle, margin: 0 }}>Registered Baggage Items for Claim {claim.id}</h3>

                <button onClick={onClose} style={{ border: 'none', background: 'none', cursor: 'pointer', color: 'var(--color-error, #dc3545)' }}>✖ Close details</button>
            </div>

            <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', marginTop: '1rem' }}>
                {claim.items && claim.items.length > 0 ? (
                    claim.items.map(item => {
                        const isDropped = item.status === 'DROPPED';
                        const isCollected = item.status === 'CLAIMED';
                        const busy = updatingBaggageId === item.id;

                        return (
                            <div key={item.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', backgroundColor: 'var(--color-surface-offset)', padding: '0.8rem 1.2rem', borderRadius: '0.5rem' }}>
                                <div>
                                    <div>Tag Number: <strong style={{ fontSize: '1.1rem' }}>{item.tagNumber}</strong></div>
                                    <div>Item ID: <span style={{ fontSize: '0.85rem', fontFamily: 'monospace' }}>{item.id}</span></div>
                                </div>

                                <div style={{ display: 'flex', alignItems: 'center', gap: '0.8rem' }}>
                                    <span style={S.itemStatusBadge}>{displayStatus(item.status)}</span>

                                    {!isDropped && !isCollected && (
                                        <button
                                            onClick={() => onUpdateStatus(item.id, 'DROPPED')}
                                            disabled={busy}
                                            style={S.dropBtn}
                                        >
                                            Declare dropped
                                        </button>
                                    )}

                                    {!isCollected && (
                                        <button
                                            onClick={() => {
                                                if (window.confirm('Confirm this baggage item was collected?')) {
                                                    onUpdateStatus(item.id, 'CLAIMED');
                                                }
                                            }}
                                            disabled={busy}
                                            style={S.collectBtn}
                                        >
                                            Declare collected
                                        </button>
                                    )}

                                    {busy && <span>⏳</span>}
                                </div>
                            </div>
                        );
                    })
                ) : (
                    <p style={{ color: 'var(--color-text-muted)', fontStyle: 'italic' }}>No items registered in this baggage claim.</p>
                )}
            </div>
        </div>
    );
};

const BaggageHandlerDashboard: React.FC = () => {
    const [bagClaims, setBagClaims] = useState<BaggageClaimDTO[]>([]);
    const [selectedClaim, setSelectedClaim] = useState<BaggageClaimDTO | null>(null);

    const [loading, setLoading] = useState(false);
    const [updatingBaggageId, setUpdatingBaggageId] = useState<string | null>(null);
    const [error, setError] = useState<string | null>(null);

    const handleSearchBaggages = async (params: { passengerId: string; bookingId: string; flightId: string }) => {
        setError(null);
        setLoading(true);
        try {
            const claimsResult = await getBaggageClaims({
                passengerId: params.passengerId || undefined,
                bookingId: params.bookingId || undefined,
                flightId: params.flightId || undefined
            });
            setBagClaims(claimsResult);
            setSelectedClaim(null);
            if (claimsResult.length === 0) {
                alert('No baggage claims found');
            }
        } catch (err: any) {
            setError(err.message || 'Failed to fetch baggage claims');
        } finally {
            setLoading(false);
        }
    };

    const handleUpdateBaggageStatus = async (itemId: string, newStatus: ItemStatus) => {
        setUpdatingBaggageId(itemId);
        try {
            const updated = await updateBaggageItemStatus(itemId, newStatus);
            if (selectedClaim) {
                setSelectedClaim(prev => {
                    if (!prev) return null;
                    return {
                        ...prev,
                        items: prev.items?.map(it => it.id === itemId ? updated : it) || []
                    };
                });
            }
            alert(`Baggage item declared ${displayStatus(newStatus)}`);
        } catch (err: any) {
            alert(`Failed to update baggage status: ${err.message}`);
        } finally {
            setUpdatingBaggageId(null);
        }
    };

    return (
        <section style={S.section}>
            <h2 style={S.sectionTitle}>Baggage Operations Desk</h2>

            {error && (
                <div style={S.errorBox}>
                    <p style={{ margin: 0, fontWeight: 600 }}>Error:</p>
                    <span>{error}</span>
                </div>
            )}

            {loading && <div style={{ marginBottom: '1rem', fontStyle: 'italic', color: 'var(--color-text-muted)' }}>Querying baggage registry...</div>}

            <div style={S.columnsGrid}>
                <BaggageSearchForm onSearch={handleSearchBaggages} />
                <BaggageClaimsList
                    claims={bagClaims}
                    onSelectClaim={setSelectedClaim}
                    loading={loading}
                />
            </div>

            {selectedClaim && (
                <BaggageItemsManager
                    claim={selectedClaim}
                    onClose={() => setSelectedClaim(null)}
                    onUpdateStatus={handleUpdateBaggageStatus}
                    updatingBaggageId={updatingBaggageId}
                />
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
    columnsGrid: {
        display: 'grid',
        gridTemplateColumns: '1fr 1.5fr',
        gap: '2rem',
    },
    dashboardBox: {
        backgroundColor: 'var(--color-surface)',
        border: '1px solid var(--color-border)',
        borderRadius: '0.75rem',
        padding: '1.5rem',
        boxShadow: 'var(--shadow)',
    },
    boxTitle: {
        fontSize: '1.25rem',
        fontWeight: 600,
        color: 'var(--text-h)',
        margin: '0 0 1rem 0',
        borderBottom: '1px solid var(--color-border)',
        paddingBottom: '0.5rem',
    },
    searchForm: {
        display: 'flex',
        flexDirection: 'column',
        gap: '1rem',
    },
    formGroup: {
        display: 'flex',
        flexDirection: 'column',
        gap: '0.3rem',
    },
    label: {
        fontSize: '0.8rem',
        fontWeight: 600,
        color: 'var(--color-text-muted)',
    },
    inputText: {
        padding: '0.6rem',
        borderRadius: '0.4rem',
        border: '1px solid var(--color-border)',
        backgroundColor: 'var(--color-surface-2)',
        color: 'var(--color-text)',
        fontSize: '0.9rem',
        outline: 'none',
    },
    primaryBtn: {
        backgroundColor: 'var(--color-primary)',
        color: '#fff',
        border: 'none',
        borderRadius: '0.4rem',
        padding: '0.6rem 1.2rem',
        fontSize: '0.95rem',
        fontWeight: 600,
        cursor: 'pointer',
        alignSelf: 'flex-start',
    },
    actionBtn: {
        backgroundColor: 'transparent',
        color: 'var(--color-primary)',
        border: '1px solid var(--color-primary)',
        borderRadius: '0.25rem',
        padding: '0.2rem 0.5rem',
        fontSize: '0.85rem',
        fontWeight: 600,
        cursor: 'pointer',
    },
    tableWrapper: {
        overflowX: 'auto',
    },
    table: {
        width: '100%',
        borderCollapse: 'collapse',
        textAlign: 'left',
        fontSize: '0.9rem',
    },
    itemStatusBadge: {
        backgroundColor: 'var(--color-primary-highlight)',
        color: 'var(--color-primary)',
        padding: '0.25rem 0.6rem',
        borderRadius: '0.25rem',
        fontSize: '0.8rem',
        fontWeight: 600,
    },
    dropBtn: {
        backgroundColor: 'var(--color-primary)',
        color: '#fff',
        border: 'none',
        borderRadius: '0.4rem',
        padding: '0.4rem 0.9rem',
        fontSize: '0.85rem',
        fontWeight: 600,
        cursor: 'pointer',
        whiteSpace: 'nowrap',
    },
    collectBtn: {
        backgroundColor: '#16a34a',
        color: '#fff',
        border: 'none',
        borderRadius: '0.4rem',
        padding: '0.4rem 0.9rem',
        fontSize: '0.85rem',
        fontWeight: 600,
        cursor: 'pointer',
        whiteSpace: 'nowrap',
    },
    infoCard: {
        backgroundColor: 'var(--color-surface)',
        border: '1px solid var(--color-border)',
        borderRadius: '0.75rem',
        padding: '1.5rem',
        boxShadow: 'var(--shadow)',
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

export default BaggageHandlerDashboard;
