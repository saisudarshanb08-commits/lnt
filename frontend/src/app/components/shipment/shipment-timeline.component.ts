import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { ShipmentService } from '../../services/shipment.service';
import { TrackingEventService } from '../../services/tracking-event.service';
import { HubService } from '../../services/hub.service';
import { TimelineDTO } from '../../models/shipment.model';
import { TrackingEventRequest } from '../../models/tracking-event.model';
import { Hub } from '../../models/hub.model';

@Component({
  selector: 'app-shipment-timeline',
  templateUrl: './shipment-timeline.component.html',
  styleUrls: []
})
export class ShipmentTimelineComponent implements OnInit {
  trackingNumber = '';
  timelineData: TimelineDTO | null = null;
  hubs: Hub[] = [];
  loading = true;
  errorMessage: string | null = null;
  successMessage: string | null = null;

  // New Event Form State
  isAddEventOpen = false;
  submittingEvent = false;
  newEvent: TrackingEventRequest = this.getEmptyEvent();

  // Milestone Stages Definition
  readonly stages = ['BOOKED', 'PICKED_UP', 'IN_TRANSIT', 'OUT_FOR_DELIVERY', 'DELIVERED'];

  constructor(
    private route: ActivatedRoute,
    private shipmentService: ShipmentService,
    private trackingEventService: TrackingEventService,
    private hubService: HubService
  ) {}

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      this.trackingNumber = params.get('trackingNumber') || '';
      if (this.trackingNumber) {
        this.loadTimeline();
        this.loadHubs();
      }
    });
  }

  loadTimeline(): void {
    this.loading = true;
    this.errorMessage = null;
    this.shipmentService.getTimeline(this.trackingNumber).subscribe({
      next: (res) => {
        this.timelineData = res.data;
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = err.error?.message || `Consignment with tracking number '${this.trackingNumber}' was not found.`;
        this.loading = false;
      }
    });
  }

  loadHubs(): void {
    this.hubService.getAll().subscribe({
      next: (res) => {
        this.hubs = res.data || [];
      },
      error: (err) => console.error(err)
    });
  }

  openAddEventModal(): void {
    if (!this.timelineData) return;
    this.newEvent = this.getEmptyEvent();
    this.newEvent.shipmentId = this.timelineData.shipment.shipmentId!;
    this.newEvent.hubId = this.timelineData.shipment.originHub.hubId;
    this.isAddEventOpen = true;
  }

  closeAddEventModal(): void {
    this.isAddEventOpen = false;
    this.newEvent = this.getEmptyEvent();
  }

  submitNewEvent(): void {
    this.errorMessage = null;
    this.successMessage = null;

    if (!this.newEvent.eventStatus || !this.newEvent.remarks || !this.newEvent.updatedBy) {
      this.errorMessage = 'Please complete status, remarks and updated by fields.';
      return;
    }

    this.submittingEvent = true;
    this.trackingEventService.append(this.newEvent).subscribe({
      next: (res) => {
        this.submittingEvent = false;
        this.successMessage = `Milestone event '${res.data.eventStatus}' successfully recorded! Shipment status updated.`;
        this.closeAddEventModal();
        this.loadTimeline(); // Refreshes timeline and updated shipment status
      },
      error: (err) => {
        this.submittingEvent = false;
        this.errorMessage = err.error?.message || 'Failed to record tracking milestone.';
      }
    });
  }

  getStageIndex(status: string): number {
    return this.stages.indexOf(status?.toUpperCase());
  }

  getStatusClass(status: string): string {
    if (!status) return 'status-booked';
    return 'status-' + status.toLowerCase();
  }

  private getEmptyEvent(): TrackingEventRequest {
    return {
      shipmentId: 0,
      eventStatus: 'IN_TRANSIT',
      hubId: null,
      remarks: '',
      updatedBy: 'Operations Staff'
    };
  }
}
