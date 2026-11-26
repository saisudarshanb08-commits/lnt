import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { DashboardComponent } from './components/dashboard/dashboard.component';
import { CustomerListComponent } from './components/customer/customer-list.component';
import { DriverListComponent } from './components/driver/driver-list.component';
import { HubListComponent } from './components/hub/hub-list.component';
import { ShipmentListComponent } from './components/shipment/shipment-list.component';
import { ShipmentFormComponent } from './components/shipment/shipment-form.component';
import { ShipmentTimelineComponent } from './components/shipment/shipment-timeline.component';
import { TrackSearchComponent } from './components/tracking/track-search.component';

const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  { path: 'dashboard', component: DashboardComponent },
  { path: 'customers', component: CustomerListComponent },
  { path: 'drivers', component: DriverListComponent },
  { path: 'hubs', component: HubListComponent },
  { path: 'shipments', component: ShipmentListComponent },
  { path: 'shipments/new', component: ShipmentFormComponent },
  { path: 'shipments/:trackingNumber/timeline', component: ShipmentTimelineComponent },
  { path: 'track', component: TrackSearchComponent },
  { path: '**', redirectTo: 'dashboard' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes, { useHash: true })],
  exports: [RouterModule]
})
export class AppRoutingModule {}
