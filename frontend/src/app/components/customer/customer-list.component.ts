import { Component, OnInit } from '@angular/core';
import { CustomerService } from '../../services/customer.service';
import { Customer } from '../../models/customer.model';

@Component({
  selector: 'app-customer-list',
  templateUrl: './customer-list.component.html',
  styleUrls: []
})
export class CustomerListComponent implements OnInit {
  customers: Customer[] = [];
  loading = true;
  searchTerm = '';
  errorMessage: string | null = null;
  successMessage: string | null = null;

  // Form State
  isModalOpen = false;
  isEditMode = false;
  currentCustomer: Customer = this.getEmptyCustomer();

  constructor(private customerService: CustomerService) {}

  ngOnInit(): void {
    this.loadCustomers();
  }

  loadCustomers(): void {
    this.loading = true;
    this.errorMessage = null;
    this.customerService.getAll(this.searchTerm).subscribe({
      next: (res) => {
        this.customers = res.data || [];
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Failed to fetch customers from server.';
        this.loading = false;
      }
    });
  }

  onSearch(): void {
    this.loadCustomers();
  }

  openCreateModal(): void {
    this.isEditMode = false;
    this.currentCustomer = this.getEmptyCustomer();
    // Pre-generate a code
    this.currentCustomer.customerCode = 'CUST-' + Math.floor(1000 + Math.random() * 9000);
    this.isModalOpen = true;
  }

  openEditModal(customer: Customer): void {
    this.isEditMode = true;
    this.currentCustomer = { ...customer };
    this.isModalOpen = true;
  }

  closeModal(): void {
    this.isModalOpen = false;
    this.currentCustomer = this.getEmptyCustomer();
  }

  saveCustomer(): void {
    this.errorMessage = null;
    this.successMessage = null;

    if (!this.currentCustomer.name || !this.currentCustomer.customerCode || !this.currentCustomer.phone || !this.currentCustomer.email) {
      this.errorMessage = 'Please complete all mandatory customer fields.';
      return;
    }

    if (this.isEditMode && this.currentCustomer.customerId) {
      this.customerService.update(this.currentCustomer.customerId, this.currentCustomer).subscribe({
        next: () => {
          this.successMessage = 'Customer updated successfully!';
          this.closeModal();
          this.loadCustomers();
        },
        error: (err) => {
          this.errorMessage = err.error?.message || 'Failed to update customer.';
        }
      });
    } else {
      this.customerService.create(this.currentCustomer).subscribe({
        next: () => {
          this.successMessage = 'New customer registered successfully!';
          this.closeModal();
          this.loadCustomers();
        },
        error: (err) => {
          this.errorMessage = err.error?.message || 'Failed to create customer.';
        }
      });
    }
  }

  deleteCustomer(id: number): void {
    if (!confirm('Are you sure you want to delete this customer? Operation will be rejected if active shipments exist.')) {
      return;
    }

    this.errorMessage = null;
    this.successMessage = null;
    this.customerService.delete(id).subscribe({
      next: () => {
        this.successMessage = 'Customer deleted successfully!';
        this.loadCustomers();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Unable to delete customer. Ensure no shipments reference this customer.';
      }
    });
  }

  private getEmptyCustomer(): Customer {
    return {
      customerCode: '',
      name: '',
      phone: '',
      email: '',
      customerType: 'CORPORATE'
    };
  }
}
