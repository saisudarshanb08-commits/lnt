import { Component, OnInit } from '@angular/core';
import { DashboardService } from '../../services/dashboard.service';
import { DashboardSummary } from '../../models/dashboard-summary.model';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: []
})
export class DashboardComponent implements OnInit {
  summary: DashboardSummary | null = null;
  loading = true;
  error: string | null = null;

  constructor(private dashboardService: DashboardService) {}

  ngOnInit(): void {
    this.loadSummary();
  }

  loadSummary(): void {
    this.loading = true;
    this.error = null;
    this.dashboardService.getSummary().subscribe({
      next: (res) => {
        if (res && res.data) {
          this.summary = res.data;
        }
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Failed to load dashboard metrics from backend. Ensure Spring Boot API is running on http://localhost:8080.';
        this.loading = false;
        console.error(err);
      }
    });
  }

  getStatusClass(status: string): string {
    if (!status) return 'status-booked';
    return 'status-' + status.toLowerCase();
  }
}
