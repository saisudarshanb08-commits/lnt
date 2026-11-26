import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule } from '@angular/common/http';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { NavbarComponent } from './components/navbar/navbar.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { CustomerListComponent } from './components/customer/customer-list.component';
import { DriverListComponent } from './components/driver/driver-list.component';
import { HubListComponent } from './components/hub/hub-list.component';
import { ShipmentListComponent } from './components/shipment/shipment-list.component';
import { ShipmentFormComponent } from './components/shipment/shipment-form.component';
import { ShipmentTimelineComponent } from './components/shipment/shipment-timeline.component';
import { TrackSearchComponent } from './components/tracking/track-search.component';

@NgModule({
  declarations: [
    AppComponent,
    NavbarComponent,
    DashboardComponent,
    CustomerListComponent,
    DriverListComponent,
    HubListComponent,
    ShipmentListComponent,
    ShipmentFormComponent,
    ShipmentTimelineComponent,
    TrackSearchComponent
  ],
  imports: [
    BrowserModule,
    HttpClientModule,
    FormsModule,
    ReactiveFormsModule,
    AppRoutingModule
  ],
  providers: [],
  bootstrap: [AppComponent]
})
export class AppModule {}
