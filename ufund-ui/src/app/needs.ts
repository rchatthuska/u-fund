export type Need = MonetaryNeed | VolunteerNeed | PhysicalNeed;

export interface NeedBase {
  id: number;
  name: string;
  description: string;
  headerImageUrl?: string;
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

export function amount(need: Need): number {
  if ('targetAmount' in need && 'amountFunded' in need) {
    return need.targetAmount - need.amountFunded;
  }
  if ('hoursRequired' in need && 'hoursPledged' in need) {
    return need.hoursRequired - need.hoursPledged;
  }
  if ('quantityRequired' in need && 'quantityProvided' in need) {
    return need.quantityRequired - need.quantityProvided;
  }

  // have fun debugging this :-)
  return NaN;
}
