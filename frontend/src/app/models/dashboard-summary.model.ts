import { Shipment } from './shipment.model';

export interface DashboardSummary {
  totalShipments: number;
  bookedCount: number;
  pickedUpCount: number;
  inTransitCount: number;
  outForDeliveryCount: number;
  deliveredCount: number;
  cancelledCount: number;
  overdueCount: number;
  totalCustomers: number;
  totalDrivers: number;
  availableDrivers: number;
  totalHubs: number;
  overdueShipments: Shipment[];
  recentShipments: Shipment[];
}
