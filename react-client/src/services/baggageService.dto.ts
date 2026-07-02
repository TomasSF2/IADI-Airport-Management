import type {ItemStatus} from "../models/baggage.model.ts";

export interface BaggageItemDTO {
    id: string;
    claimId: string;
    tagNumber: string;
    status: ItemStatus;
}

export interface BaggageClaimDTO {
    id: string;
    passengerId: string;
    bookingId: string;
    flightId: string;
    receiptIssued: boolean;
    createdAt: string;
    items?: BaggageItemDTO[];
}

export interface OpenBaggageClaimRequest {
    passengerId: string;
    bookingId: string;
    flightId: string;
}

export interface RegisterBaggageItemRequest {
    tagNumber: string;
}
