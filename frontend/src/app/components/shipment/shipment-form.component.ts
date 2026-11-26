import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ShipmentService } from '../../services/shipment.service';
import { CustomerService } from '../../services/customer.service';
import { DriverService } from '../../services/driver.service';
import { HubService } from '../../services/hub.service';
import { Customer } from '../../models/customer.model';
import { Driver } from '../../models/driver.model';
import { Hub } from '../../models/hub.model';

@Component({
  selector: 'app-shipment-form',
  templateUrl: './shipment-form.component.html',
  styleUrls: []
})
export class ShipmentFormComponent implements OnInit {
  shipmentForm!: FormGroup;
  customers: Customer[] = [];
  drivers: Driver[] = [];
  hubs: Hub[] = [];

  loadingData = true;
  submitting = false;
  errorMessage: string | null = null;
  successMessage: string | null = null;

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private shipmentService: ShipmentService,
    private customerService: CustomerService,
    private driverService: DriverService,
    private hubService: HubService
  ) {}

  ngOnInit(): void {
    const today = new Date().toISOString().substring(0, 10);
    const expected = new Date(Date.now() + 4 * 24 * 60 * 60 * 1000).toISOString().substring(0, 10);

    this.shipmentForm = this.fb.group({
      trackingNumber: [''],
      customerId: ['', Validators.required],
      driverId: [null],
      originHubId: ['', Validators.required],
      destinationAddress: ['', [Validators.required, Validators.maxLength(255)]],
      destinationCity: ['', [Validators.required, Validators.maxLength(60)]],
      createdDate: [today, Validators.required],
      expectedDeliveryDate: [expected, Validators.required],
      weight: ['', [Validators.required, Validators.min(0.01)]]
    });

    this.loadDropdownData();
  }

  loadDropdownData(): void {
    this.loadingData = true;
    this.customerService.getAll().subscribe({
      next: (cRes) => {
        this.customers = cRes.data || [];
        this.hubService.getAll().subscribe({
          next: (hRes) => {
            this.hubs = hRes.data || [];
            this.driverService.getAll().subscribe({
              next: (dRes) => {
                this.drivers = dRes.data || [];
                this.loadingData = false;
              },
              error: () => (this.loadingData = false)
            });
          },
          error: () => (this.loadingData = false)
        });
      },
      error: () => (this.loadingData = false)
    });
  }

  onSubmit(): void {
    this.errorMessage = null;
    this.successMessage = null;

    if (this.shipmentForm.invalid) {
      this.shipmentForm.markAllAsTouched();
      this.errorMessage = 'Please complete all required fields correctly.';
      return;
    }

    const val = this.shipmentForm.value;

    // Frontend validation: Expected date must not precede created date
    if (new Date(val.expectedDeliveryDate) < new Date(val.createdDate)) {
      this.errorMessage = 'Expected delivery date cannot be before creation date.';
      return;
    }

    this.submitting = true;

    const payload = {
      ...val,
      customerId: Number(val.customerId),
      originHubId: Number(val.originHubId),
      driverId: val.driverId ? Number(val.driverId) : null,
      weight: Number(val.weight),
      trackingNumber: val.trackingNumber?.trim() ? val.trackingNumber.trim() : undefined
    };

    this.shipmentService.create(payload).subscribe({
      next: (res) => {
        this.submitting = false;
        this.successMessage = `Consignment booked successfully with Tracking #: ${res.data.trackingNumber}!`;
        setTimeout(() => {
          this.router.navigate(['/shipments', res.data.trackingNumber, 'timeline']);
        }, 1200);
      },
      error: (err) => {
        this.submitting = false;
        this.errorMessage = err.error?.message || 'Failed to create shipment. Check data integrity.';
      }
    });
  }
}
