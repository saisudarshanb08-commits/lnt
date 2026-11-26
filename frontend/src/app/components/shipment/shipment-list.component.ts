import { Component, OnInit } from '@angular/core';
import { ShipmentService } from '../../services/shipment.service';
import { DriverService } from '../../services/driver.service';
import { Shipment } from '../../models/shipment.model';
import { Driver } from '../../models/driver.model';

@Component({
  selector: 'app-shipment-list',
  templateUrl: './shipment-list.component.html',
  styleUrls: []
})
export class ShipmentListComponent implements OnInit {
  shipments: Shipment[] = [];
  availableDrivers: Driver[] = [];
  loading = true;
  searchTerm = '';
  selectedStatus = '';
  errorMessage: string | null = null;
  successMessage: string | null = null;

  // Quick Driver Assign Modal State
  isAssignModalOpen = false;
  selectedShipment: Shipment | null = null;
  selectedDriverId: number | null = null;

  constructor(
    private shipmentService: ShipmentService,
    private driverService: DriverService
  ) {}

  ngOnInit(): void {
    this.loadShipments();
    this.loadAvailableDrivers();
  }

  loadShipments(): void {
    this.loading = true;
    this.errorMessage = null;
    this.shipmentService.getAll(this.searchTerm, this.selectedStatus).subscribe({
      next: (res) => {
        this.shipments = res.data || [];
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Failed to fetch shipments from backend.';
        this.loading = false;
      }
    });
  }

  loadAvailableDrivers(): void {
    this.driverService.getAvailable().subscribe({
      next: (res) => {
        this.availableDrivers = res.data || [];
      },
      error: (err) => console.error(err)
    });
  }

  onFilterChange(): void {
    this.loadShipments();
  }

  openAssignModal(shipment: Shipment): void {
    this.selectedShipment = shipment;
    this.selectedDriverId = shipment.driver ? shipment.driver.driverId! : null;
    this.isAssignModalOpen = true;
  }

  closeAssignModal(): void {
    this.isAssignModalOpen = false;
    this.selectedShipment = null;
    this.selectedDriverId = null;
  }

  submitDriverAssign(): void {
    if (!this.selectedShipment || !this.selectedDriverId) {
      this.errorMessage = 'Please select a driver to assign.';
      return;
    }

    this.errorMessage = null;
    this.shipmentService.assignDriver(this.selectedShipment.shipmentId!, this.selectedDriverId).subscribe({
      next: (res) => {
        this.successMessage = `Driver successfully assigned to shipment ${res.data.trackingNumber}!`;
        this.closeAssignModal();
        this.loadShipments();
        this.loadAvailableDrivers();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Failed to assign driver.';
      }
    });
  }

  deleteShipment(id: number, trackingNumber: string): void {
    if (!confirm(`Are you sure you want to delete shipment ${trackingNumber}? Note: Shipments with tracking milestone history cannot be deleted.`)) {
      return;
    }

    this.errorMessage = null;
    this.successMessage = null;
    this.shipmentService.delete(id).subscribe({
      next: () => {
        this.successMessage = `Shipment ${trackingNumber} deleted successfully!`;
        this.loadShipments();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Cannot delete shipment: active milestone history exists. Please cancel status instead.';
      }
    });
  }

  getStatusClass(status: string): string {
    if (!status) return 'status-booked';
    return 'status-' + status.toLowerCase();
  }
}
