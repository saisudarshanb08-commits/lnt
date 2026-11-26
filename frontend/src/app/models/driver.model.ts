export interface Driver {
  driverId?: number;
  driverCode: string;
  fullName: string;
  phone: string;
  licenceNumber: string;
  availabilityStatus: string; // AVAILABLE, ON_DUTY, INACTIVE
}
