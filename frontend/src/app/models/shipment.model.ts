import { Customer } from './customer.model';
import { Driver } from './driver.model';
import { Hub } from './hub.model';
import { TrackingEvent } from './tracking-event.model';

export interface Shipment {
  shipmentId?: number;
  trackingNumber: string;
  customer: Customer;
  driver?: Driver | null;
  originHub: Hub;
  destinationAddress: string;
  destinationCity: string;
  createdDate: string;
  expectedDeliveryDate: string;
  shipmentStatus: string; // BOOKED, PICKED_UP, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, CANCELLED
  weight: number;
}

export interface ShipmentRequest {
  trackingNumber?: string;
  customerId: number;
  driverId?: number | null;
  originHubId: number;
  destinationAddress: string;
  destinationCity: string;
  createdDate: string;
  expectedDeliveryDate: string;
  weight: number;
}

export interface TimelineDTO {
  shipment: Shipment;
  events: TrackingEvent[];
  overdue: boolean;
  progressPercentage: number;
  currentStage: string;
}
