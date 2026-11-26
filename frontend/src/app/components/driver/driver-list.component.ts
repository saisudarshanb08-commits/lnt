import { Component, OnInit } from '@angular/core';
import { DriverService } from '../../services/driver.service';
import { Driver } from '../../models/driver.model';

@Component({
  selector: 'app-driver-list',
  templateUrl: './driver-list.component.html',
  styleUrls: []
})
export class DriverListComponent implements OnInit {
  drivers: Driver[] = [];
  loading = true;
  searchTerm = '';
  errorMessage: string | null = null;
  successMessage: string | null = null;

  isModalOpen = false;
  isEditMode = false;
  currentDriver: Driver = this.getEmptyDriver();

  constructor(private driverService: DriverService) {}

  ngOnInit(): void {
    this.loadDrivers();
  }

  loadDrivers(): void {
    this.loading = true;
    this.errorMessage = null;
    this.driverService.getAll(this.searchTerm).subscribe({
      next: (res) => {
        this.drivers = res.data || [];
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Failed to fetch drivers from backend.';
        this.loading = false;
      }
    });
  }

  onSearch(): void {
    this.loadDrivers();
  }

  openCreateModal(): void {
    this.isEditMode = false;
    this.currentDriver = this.getEmptyDriver();
    this.currentDriver.driverCode = 'DRV-' + Math.floor(2000 + Math.random() * 8000);
    this.isModalOpen = true;
  }

  openEditModal(driver: Driver): void {
    this.isEditMode = true;
    this.currentDriver = { ...driver };
    this.isModalOpen = true;
  }

  closeModal(): void {
    this.isModalOpen = false;
    this.currentDriver = this.getEmptyDriver();
  }

  saveDriver(): void {
    this.errorMessage = null;
    this.successMessage = null;

    if (!this.currentDriver.fullName || !this.currentDriver.driverCode || !this.currentDriver.phone || !this.currentDriver.licenceNumber) {
      this.errorMessage = 'Please fill out all required driver details.';
      return;
    }

    if (this.isEditMode && this.currentDriver.driverId) {
      this.driverService.update(this.currentDriver.driverId, this.currentDriver).subscribe({
        next: () => {
          this.successMessage = 'Driver updated successfully!';
          this.closeModal();
          this.loadDrivers();
        },
        error: (err) => {
          this.errorMessage = err.error?.message || 'Failed to update driver.';
        }
      });
    } else {
      this.driverService.create(this.currentDriver).subscribe({
        next: () => {
          this.successMessage = 'Driver registered successfully!';
          this.closeModal();
          this.loadDrivers();
        },
        error: (err) => {
          this.errorMessage = err.error?.message || 'Failed to create driver.';
        }
      });
    }
  }

  deleteDriver(id: number): void {
    if (!confirm('Are you sure you want to remove this driver? If assigned to shipments, deactivation is recommended.')) {
      return;
    }

    this.errorMessage = null;
    this.successMessage = null;
    this.driverService.delete(id).subscribe({
      next: () => {
        this.successMessage = 'Driver deleted successfully!';
        this.loadDrivers();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Could not delete driver due to active shipment association.';
      }
    });
  }

  private getEmptyDriver(): Driver {
    return {
      driverCode: '',
      fullName: '',
      phone: '',
      licenceNumber: '',
      availabilityStatus: 'AVAILABLE'
    };
  }
}
