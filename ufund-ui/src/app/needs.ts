export type Need = MonetaryNeed | VolunteerNeed | PhysicalNeed;

export interface NeedBase {
  id: number;
  name: string;
  description: string;
}

export interface MonetaryNeed extends NeedBase {
  type: 'monetary';
  targetAmount: number;
  amountFunded: number;
}

export interface VolunteerNeed extends NeedBase {
  type: 'volunteer';
  hoursRequired: number;
  hoursPledged: number;
}

export interface PhysicalNeed extends NeedBase {
  type: 'physical';
  quantityRequired: number;
  quantityProvided: number;
  unitPrice: number;
}
