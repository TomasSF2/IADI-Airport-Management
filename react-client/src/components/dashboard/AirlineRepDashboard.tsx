import React from "react";

interface AirlineRepDashboardProps {
}

const AirlineRepDashboard: React.FC<AirlineRepDashboardProps> = ({ }) => {
    return (
        <section style={S.section}>
        </section>
    );
};

const S: Record<string, React.CSSProperties> = {
    section: {
        marginBottom: '3rem',
    },
};

export default AirlineRepDashboard;
