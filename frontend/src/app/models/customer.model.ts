export interface Customer {
  customerId?: number;
  customerCode: string;
  name: string;
  phone: string;
  email: string;
  customerType: string; // CORPORATE, RETAIL, WHOLESALE, GOVERNMENT
}
