import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { ShipmentService } from '../../services/shipment.service';
import { TimelineDTO } from '../../models/shipment.model';

@Component({
  selector: 'app-track-search',
  templateUrl: './track-search.component.html',
  styleUrls: []
})
export class TrackSearchComponent implements OnInit {
  trackingInput = '';
  timelineData: TimelineDTO | null = null;
  loading = false;
  errorMessage: string | null = null;

  sampleTrackingNumbers = [
    'TRK-2026-0001',
    'TRK-2026-0002',
    'TRK-2026-0003',
    'TRK-2026-0004',
    'TRK-2026-0005'
  ];

  constructor(
    private shipmentService: ShipmentService,
    private router: Router
  ) {}

  ngOnInit(): void {}

  trackConsignment(trk?: string): void {
    const code = trk || this.trackingInput.trim();
    if (!code) {
      this.errorMessage = 'Please enter a valid tracking number.';
      return;
    }

    this.trackingInput = code;
    this.loading = true;
    this.errorMessage = null;
    this.timelineData = null;

    this.shipmentService.getTimeline(code).subscribe({
      next: (res) => {
        this.timelineData = res.data;
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = err.error?.message || `No consignment found with tracking number '${code}'. Verify number and try again.`;
        this.loading = false;
      }
    });
  }

  getStatusClass(status: string): string {
    if (!status) return 'status-booked';
    return 'status-' + status.toLowerCase();
  }
}
