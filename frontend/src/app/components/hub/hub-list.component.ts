import { Component, OnInit } from '@angular/core';
import { HubService } from '../../services/hub.service';
import { Hub } from '../../models/hub.model';

@Component({
  selector: 'app-hub-list',
  templateUrl: './hub-list.component.html',
  styleUrls: []
})
export class HubListComponent implements OnInit {
  hubs: Hub[] = [];
  loading = true;
  searchTerm = '';
  errorMessage: string | null = null;
  successMessage: string | null = null;

  isModalOpen = false;
  isEditMode = false;
  currentHub: Hub = this.getEmptyHub();

  constructor(private hubService: HubService) {}

  ngOnInit(): void {
    this.loadHubs();
  }

  loadHubs(): void {
    this.loading = true;
    this.errorMessage = null;
    this.hubService.getAll(this.searchTerm).subscribe({
      next: (res) => {
        this.hubs = res.data || [];
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Failed to load hubs from backend.';
        this.loading = false;
      }
    });
  }

  onSearch(): void {
    this.loadHubs();
  }

  openCreateModal(): void {
    this.isEditMode = false;
    this.currentHub = this.getEmptyHub();
    this.currentHub.hubCode = 'HUB-' + Math.floor(3000 + Math.random() * 7000);
    this.isModalOpen = true;
  }

  openEditModal(hub: Hub): void {
    this.isEditMode = true;
    this.currentHub = { ...hub };
    this.isModalOpen = true;
  }

  closeModal(): void {
    this.isModalOpen = false;
    this.currentHub = this.getEmptyHub();
  }

  saveHub(): void {
    this.errorMessage = null;
    this.successMessage = null;

    if (!this.currentHub.hubName || !this.currentHub.hubCode || !this.currentHub.city || !this.currentHub.address || !this.currentHub.contactNumber) {
      this.errorMessage = 'Please complete all required hub details.';
      return;
    }

    if (this.isEditMode && this.currentHub.hubId) {
      this.hubService.update(this.currentHub.hubId, this.currentHub).subscribe({
        next: () => {
          this.successMessage = 'Hub updated successfully!';
          this.closeModal();
          this.loadHubs();
        },
        error: (err) => {
          this.errorMessage = err.error?.message || 'Failed to update hub.';
        }
      });
    } else {
      this.hubService.create(this.currentHub).subscribe({
        next: () => {
          this.successMessage = 'New logistics hub registered successfully!';
          this.closeModal();
          this.loadHubs();
        },
        error: (err) => {
          this.errorMessage = err.error?.message || 'Failed to create hub.';
        }
      });
    }
  }

  deleteHub(id: number): void {
    if (!confirm('Are you sure you want to delete this logistics hub?')) {
      return;
    }

    this.errorMessage = null;
    this.successMessage = null;
    this.hubService.delete(id).subscribe({
      next: () => {
        this.successMessage = 'Logistics hub deleted successfully!';
        this.loadHubs();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Cannot delete hub: active consignments or milestones are associated with it.';
      }
    });
  }

  private getEmptyHub(): Hub {
    return {
      hubCode: '',
      hubName: '',
      city: '',
      address: '',
      contactNumber: ''
    };
  }
}
