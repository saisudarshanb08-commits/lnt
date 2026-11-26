import { Hub } from './hub.model';
import { Shipment } from './shipment.model';

export interface TrackingEvent {
  eventId?: number;
  shipment?: Shipment;
  eventDateTime: string;
  eventStatus: string;
  hub?: Hub | null;
  remarks: string;
  updatedBy: string;
}

export interface TrackingEventRequest {
  shipmentId: number;
  eventDateTime?: string;
  eventStatus: string;
  hubId?: number | null;
  remarks: string;
  updatedBy: string;
}
