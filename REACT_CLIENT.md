# Component Diagrams

![Login Page Component Diagram](/ReactComponentDiagrams/Login%20Page.jpg)

![Dashboard Page Component Diagram](/ReactComponentDiagrams/Dashboard%20Page.jpg)
## Notes

- **Role gating:** `DashboardPage` calls `hasRole(...)` and renders only the dashboard(s) matching the logged-in user's roles. The five dashboards are effectively mutually exclusive per user.
- **Stubs:** `CheckinAgentDashboard` and `AirlineRepDashboard` currently import only React and render no children.
- **Repeated cards:** `JourneyCard` and `FlightCard` are rendered in a list — one instance per journey / per flight.
---

# Architectural Decisions and Justifications

### State Management Strategies
- Decision: Distributed "Local" State with Prop-Drilling and `useMemo`
- Justification: The dashboard uses local state (`useState`) to handle real-time updates for specific entities (e.g. a single Flight or Journey).
  - Contextual Awareness: The `PassengerDashBoard` now coordinates state between `Journeys` and `Baggage`. By fetching at the dashboard level and passing them to the `PassengerBaggageTracker`, the system can dynamically determine if a passenger is eligible to "Open a Claim" based on their current travel status.
  - Efficiency: `useMemo` is used in trackers to efficiently filter eligible journeys and map flight numbers without redundant calculations on every render.

### Authentication Implementation
- Decision: Hybrid JWT and OAuth2 Strategy
- Justification: 
  - JWT: The primary mechanism for authorization. The token is parsed on the client to extract the user's identity.
  - OAuth2: Integrated to support external providers (GitHub, Google) issuing a local JWT upon successful return to the `/login` route via search parameters.
  - Persistence: `sessionStorage` ensures high security by clearing the session when the browser tab is closed

### Communication with API Gateway
- Decision: Centralized Service Layer with RESTful patterns
- Justification: Services in `src/services/` abstract the complexities of the microservices.
  - Inter-Service Linking: The frontend handles logic that bridges services (e.g. linking a `Baggage Claim` to a `Journey` from the Journey Service).
  - Error Handling: Standardized error catching ensures that backend validation errors (like "Duplicate Tag Number") are caught and displayed to the user via UI error boxes.

---

# Additional Cards — Creativity Component

### Passenger - Self-Service Flow
- Component: `PassengerBaggageTracker.tsx`
- Dynamic Eligibility: The system automatically detects if a passenger has a `CHECKED_IN` journey. If so, it presents an "Open Claim" interface.
- Item Registration: Once a claim is open, passengers can register their own baggage tag numbers directly in the app.
- Real-time VisibilityY: Passengers can track if their bags have been "Dropped" or "Collected" via status badges that update as handlers process the items.

### BaggageHandler - Operations 
- Component: `BaggageHandler.tsx`
- Operational Control: Baggage Handlers have a specialized view to search for claims and perform bulk status transitions.
- Safety Checks: The interface includes confirmation dialogs for critical actions like "Declare Collected" to