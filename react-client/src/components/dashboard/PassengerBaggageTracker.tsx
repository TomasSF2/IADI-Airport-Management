import React, { useEffect, useMemo, useState } from 'react';
import { getClaims, openClaim, registerBaggageItem } from '../../services/baggageService';
import type { BaggageClaimDTO, BaggageItemDTO } from '../../services/baggageService.dto';
import type { JourneyDTO } from '../../services/journeyService.dto';
import { JourneyStatus } from '../../models/journey.model';

interface BaggageItemRowProps {
    item: BaggageItemDTO;
}

const BaggageItemRow: React.FC<BaggageItemRowProps> = ({ item }) => {
    let badgeStyle: React.CSSProperties = S.pendingBadge;
    let label = 'Awaiting drop';

    if (item.status === 'CLAIMED') {
        badgeStyle = S.collectedBadge;
        label = '🟢 Collected';
    } else if (item.status === 'DROPPED') {
        badgeStyle = S.droppedBadge;
        label = '🔵 Dropped';
    }

    return (
        <div style={S.itemRow}>
            <div style={S.itemMeta}>
                <div>
                    <span style={S.labelFaint}>TAG NUMBER</span>
                    <div style={S.tagNum}>{item.tagNumber}</div>
                </div>
                <div>
                    <span style={S.labelFaint}>STATUS</span>
                    <div style={{ display: 'inline-block', marginTop: '0.2rem' }}>
                        <span style={badgeStyle}>{label}</span>
                    </div>
                </div>
            </div>
        </div>
    );
};

interface OpenClaimSectionProps {
    journeys: JourneyDTO[];
    onOpenClaim: (journey: JourneyDTO) => void;
    busyBookingId: string | null;
}

const OpenClaimSection: React.FC<OpenClaimSectionProps> = ({ journeys, onOpenClaim, busyBookingId }) => {
    if (journeys.length === 0) return null;
    return (
        <div style={S.openClaimBox}>
            <span style={S.labelFaint}>READY FOR BAGGAGE CLAIM</span>
            <p style={S.openClaimHint}>
                Open a baggage claim for your checked-in bookings, then register the tag numbers printed on your baggage labels.
            </p>
            <div style={S.openClaimList}>
                {journeys.map(j => (
                    <div key={`${j.bookingId}-${j.flightId}`} style={S.openClaimRow}>
                        <div>
                            <div style={S.tagNum}>{j.flightNumber || 'Flight'}</div>
                            <div style={S.openClaimMeta}>Travel date: {j.travelDate}</div>
                            <div style={S.openClaimMeta}>
                                Booking: <span style={{ fontFamily: 'var(--mono)' }}>{j.bookingId.substring(0, 8)}...</span>
                            </div>
                        </div>
                        <button
                            onClick={() => onOpenClaim(j)}
                            disabled={busyBookingId === j.bookingId}
                            style={S.openClaimBtn}
                        >
                            {busyBookingId === j.bookingId ? 'Opening...' : 'Open Claim'}
                        </button>
                    </div>
                ))}
            </div>
        </div>
    );
};

interface BaggageClaimCardProps {
    claim: BaggageClaimDTO;
    flightNumber: string | null;
    onRegisterItem: (claimId: string, tagNumber: string) => void;
    registering: boolean;
}

const BaggageClaimCard: React.FC<BaggageClaimCardProps> = ({ claim, flightNumber, onRegisterItem, registering }) => {
    const [tagNumber, setTagNumber] = useState('');

    const handleSubmit = (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        const trimmed = tagNumber.trim();
        if (!trimmed) return;
        onRegisterItem(claim.id, trimmed);
        setTagNumber('');
    };

    return (
        <div style={S.claimCard}>
            <div style={S.claimInfo}>
                <div>
                    <span style={S.labelFaint}>FLIGHT</span>
                    <div style={S.refCode}>{flightNumber || '—'}</div>
                </div>
                <div>
                    <span style={S.labelFaint}>CLAIM REFERENCE</span>
                    <div style={S.refCode}>{claim.id}</div>
                </div>
                <div>
                    <span style={S.labelFaint}>BOOKING REFERENCE</span>
                    <div style={S.refCode}>{claim.bookingId}</div>
                </div>
                <div>
                    <span style={S.labelFaint}>CLAIM STATUS</span>
                    <div style={{ fontWeight: 600, color: claim.receiptIssued ? 'var(--color-primary)' : 'var(--color-error)' }}>
                        {claim.receiptIssued ? '✅ Dropped / receipt issued' : '🟡 Open for item registration'}
                    </div>
                </div>
            </div>

            <div style={S.itemsList}>
                {claim.items && claim.items.length > 0 ? (
                    claim.items.map(item => (
                        <BaggageItemRow key={item.id} item={item} />
                    ))
                ) : (
                    <p style={{ color: 'var(--color-text-muted)', fontStyle: 'italic', margin: 0 }}>
                        No checked items registered under this claim reference.
                    </p>
                )}
            </div>

            {!claim.receiptIssued ? (
                <form onSubmit={handleSubmit} style={S.addItemForm}>
                    <div style={{ flex: 1 }}>
                        <span style={S.labelFaint}>ADD BAGGAGE ITEM</span>
                        <input
                            type="text"
                            value={tagNumber}
                            onChange={(e) => setTagNumber(e.target.value)}
                            placeholder="Tag number (e.g. TP-LIS-0001)"
                            style={S.tagInput}
                        />
                    </div>
                    <button type="submit" disabled={registering || !tagNumber.trim()} style={S.addItemBtn}>
                        {registering ? 'Adding...' : 'Add Item'}
                    </button>
                </form>
            ) : (
                <p style={S.droppedNote}>
                    This claim has already been dropped. New items cannot be added to it.
                </p>
            )}
        </div>
    );
};

interface PassengerBaggageTrackerProps {
    passengerId: string;
    journeys: JourneyDTO[];
}

const PassengerBaggageTracker: React.FC<PassengerBaggageTrackerProps> = ({ passengerId, journeys }) => {
    const [claimsList, setClaimsList] = useState<BaggageClaimDTO[]>([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [actionError, setActionError] = useState<string | null>(null);
    const [openingBookingId, setOpeningBookingId] = useState<string | null>(null);
    const [registeringClaimId, setRegisteringClaimId] = useState<string | null>(null);

    const loadBaggage = async () => {
        setLoading(true);
        setError(null);
        try {
            const data = await getClaims({ passengerId });
            setClaimsList(data);
        } catch (err: any) {
            setError(err.message || 'Failed to sync luggage tracking data.');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        if (passengerId) {
            loadBaggage();
        }
    }, [passengerId]);

    const claimedFlightKeys = useMemo(
        () => new Set(claimsList.map(c => `${c.bookingId}::${c.flightId}`)),
        [claimsList]
    );

    const eligibleJourneys = useMemo(
        () => journeys.filter(
            j => j.status === JourneyStatus.CHECKED_IN && !claimedFlightKeys.has(`${j.bookingId}::${j.flightId}`)
        ),
        [journeys, claimedFlightKeys]
    );

    const flightNumberByFlightId = useMemo(
        () => new Map(journeys.map(j => [j.flightId, j.flightNumber])),
        [journeys]
    );

    const handleOpenClaim = async (journey: JourneyDTO) => {
        setActionError(null);
        setOpeningBookingId(journey.bookingId);
        try {
            await openClaim({
                passengerId,
                bookingId: journey.bookingId,
                flightId: journey.flightId
            });
            await loadBaggage();
        } catch (err: any) {
            setActionError(err.message || 'Failed to open baggage claim');
        } finally {
            setOpeningBookingId(null);
        }
    };

    const handleRegisterItem = async (claimId: string, tagNumber: string) => {
        setActionError(null);
        setRegisteringClaimId(claimId);
        try {
            await registerBaggageItem(claimId, { tagNumber });
            await loadBaggage();
        } catch (err: any) {
            setActionError(err.message || 'Failed to register baggage item');
        } finally {
            setRegisteringClaimId(null);
        }
    };

    return (
        <div style={S.container}>
            <div style={S.headerRow}>
                <h3 style={S.title}>My Baggage</h3>
                <button
                    onClick={loadBaggage}
                    style={S.refreshBtn}
                    disabled={loading}
                    title="Refresh baggage status"
                >
                    {loading ? 'Refreshing...' : 'Sync Bag Status'}
                </button>
            </div>

            {error && (
                <div style={S.errorBox}>
                    <span>{error}</span>
                </div>
            )}

            {actionError && (
                <div style={S.errorBox}>
                    <span>{actionError}</span>
                </div>
            )}

            <OpenClaimSection
                journeys={eligibleJourneys}
                onOpenClaim={handleOpenClaim}
                busyBookingId={openingBookingId}
            />

            {loading && claimsList.length === 0 && (
                <div style={S.loadingText}>Syncing baggage carousel coordinates...</div>
            )}

            {!loading && claimsList.length === 0 && (
                <div style={S.emptyState}>
                    <p style={{ fontStyle: 'italic', color: 'var(--color-text-muted)' }}>
                        No baggage claims registered under your passenger ID.
                    </p>
                </div>
            )}

            {claimsList.map(claim => (
                <BaggageClaimCard
                    key={claim.id}
                    claim={claim}
                    flightNumber={flightNumberByFlightId.get(claim.flightId) ?? null}
                    onRegisterItem={handleRegisterItem}
                    registering={registeringClaimId === claim.id}
                />
            ))}
        </div>
    );
};

const S: Record<string, React.CSSProperties> = {
    container: {
        backgroundColor: 'var(--color-surface)',
        border: '1px solid var(--color-border)',
        borderRadius: '0.75rem',
        padding: '1.5rem',
        boxShadow: 'var(--shadow)',
        marginTop: '2.5rem',
    },
    headerRow: {
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        borderBottom: '1px solid var(--color-border)',
        paddingBottom: '0.8rem',
        marginBottom: '1.5rem',
    },
    title: {
        fontSize: '1.3rem',
        fontWeight: 600,
        color: 'var(--text-h)',
        margin: 0,
    },
    refreshBtn: {
        backgroundColor: 'transparent',
        border: '1px solid var(--color-primary)',
        color: 'var(--color-primary)',
        padding: '0.4rem 0.8rem',
        borderRadius: '0.35rem',
        fontSize: '0.85rem',
        fontWeight: 600,
        cursor: 'pointer',
    },
    loadingText: {
        fontStyle: 'italic',
        color: 'var(--color-text-muted)',
        padding: '1rem 0',
    },
    emptyState: {
        padding: '1rem 0',
    },
    errorBox: {
        backgroundColor: 'var(--color-error-highlight)',
        color: 'var(--color-error)',
        padding: '0.8rem',
        borderRadius: '0.4rem',
        marginBottom: '1rem',
        fontSize: '0.9rem',
    },
    openClaimBox: {
        backgroundColor: 'var(--color-surface-2)',
        border: '1px dashed var(--color-border)',
        borderRadius: '0.6rem',
        padding: '1.2rem',
        marginBottom: '1.5rem',
    },
    openClaimHint: {
        fontSize: '0.85rem',
        color: 'var(--color-text-muted)',
        margin: '0.4rem 0 1rem 0',
    },
    openClaimList: {
        display: 'flex',
        flexDirection: 'column',
        gap: '0.8rem',
    },
    openClaimRow: {
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        backgroundColor: 'var(--color-bg)',
        border: '1px solid var(--color-border)',
        borderRadius: '0.5rem',
        padding: '0.8rem 1rem',
        gap: '1rem',
    },
    openClaimMeta: {
        fontSize: '0.8rem',
        color: 'var(--color-text-muted)',
        marginTop: '0.15rem',
    },
    openClaimBtn: {
        backgroundColor: 'var(--color-primary)',
        color: '#fff',
        border: 'none',
        borderRadius: '0.4rem',
        padding: '0.5rem 1rem',
        fontSize: '0.9rem',
        fontWeight: 600,
        cursor: 'pointer',
        whiteSpace: 'nowrap',
    },
    claimCard: {
        backgroundColor: 'var(--color-surface-2)',
        border: '1px solid var(--color-border)',
        borderRadius: '0.6rem',
        padding: '1.2rem',
        marginBottom: '1.5rem',
    },
    claimInfo: {
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))',
        gap: '1rem',
        borderBottom: '1px solid var(--color-divider)',
        paddingBottom: '1rem',
        marginBottom: '1rem',
    },
    labelFaint: {
        fontSize: '0.65rem',
        fontWeight: 600,
        color: 'var(--color-text-muted)',
        textTransform: 'uppercase',
        letterSpacing: '0.05em',
        display: 'block',
        marginBottom: '0.2rem',
    },
    refCode: {
        fontSize: '0.95rem',
        fontWeight: 600,
        color: 'var(--text-h)',
        fontFamily: 'var(--mono)',
    },
    itemsList: {
        display: 'flex',
        flexDirection: 'column',
        gap: '1rem',
    },
    itemRow: {
        backgroundColor: 'var(--color-bg)',
        border: '1px solid var(--color-border)',
        borderRadius: '0.5rem',
        padding: '1rem',
    },
    itemMeta: {
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        flexWrap: 'wrap',
        gap: '1rem',
    },
    tagNum: {
        fontSize: '1.1rem',
        fontWeight: 700,
        color: 'var(--text-h)',
        fontFamily: 'var(--mono)',
    },
    droppedBadge: {
        backgroundColor: 'var(--color-primary-highlight)',
        color: 'var(--color-primary)',
        padding: '0.2rem 0.6rem',
        borderRadius: '0.25rem',
        fontSize: '0.8rem',
        fontWeight: 600,
    },
    collectedBadge: {
        backgroundColor: '#dcfce7',
        color: '#15803d',
        padding: '0.2rem 0.6rem',
        borderRadius: '0.25rem',
        fontSize: '0.8rem',
        fontWeight: 600,
    },
    pendingBadge: {
        backgroundColor: 'var(--color-surface-offset, var(--color-surface-2))',
        color: 'var(--color-text-muted)',
        padding: '0.2rem 0.6rem',
        borderRadius: '0.25rem',
        fontSize: '0.8rem',
        fontWeight: 600,
    },
    addItemForm: {
        display: 'flex',
        alignItems: 'flex-end',
        gap: '0.8rem',
        marginTop: '1.25rem',
        paddingTop: '1rem',
        borderTop: '1px solid var(--color-divider)',
    },
    tagInput: {
        width: '100%',
        padding: '0.55rem 0.7rem',
        borderRadius: '0.4rem',
        border: '1px solid var(--color-border)',
        backgroundColor: 'var(--color-surface)',
        color: 'var(--color-text)',
        fontSize: '0.9rem',
        outline: 'none',
        marginTop: '0.2rem',
    },
    addItemBtn: {
        backgroundColor: 'var(--color-primary)',
        color: '#fff',
        border: 'none',
        borderRadius: '0.4rem',
        padding: '0.55rem 1.1rem',
        fontSize: '0.9rem',
        fontWeight: 600,
        cursor: 'pointer',
        whiteSpace: 'nowrap',
    },
    droppedNote: {
        fontSize: '0.85rem',
        color: 'var(--color-text-muted)',
        fontStyle: 'italic',
        marginTop: '1.25rem',
        paddingTop: '1rem',
        borderTop: '1px solid var(--color-divider)',
    },
};

export default PassengerBaggageTracker;
