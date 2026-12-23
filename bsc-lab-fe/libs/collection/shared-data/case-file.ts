/** Kiểu dữ liệu theo hợp đồng collection-api.yaml trong bsc-lab-be. */

export type RecoveryStage =
  | 'NEGOTIATION'
  | 'PTP_MONITORING'
  | 'VOLUNTARY_SALE'
  | 'DEBT_SALE'
  | 'LEGAL_PREP'
  | 'LITIGATION'
  | 'ENFORCEMENT'
  | 'COLLATERAL_ENFORCEMENT'
  | 'OFF_BALANCE_RECOVERY'
  | 'CLOSED';

export type Priority = 'HIGH' | 'MEDIUM' | 'LOW';
export type DebtType = 'ON_BALANCE' | 'OFF_BALANCE';
export type CustomerType = 'INDIVIDUAL' | 'ORGANIZATION';

export interface CaseFile {
  caseId: string;
  customerName: string;
  customerType: CustomerType;
  cif: string;
  debtType: DebtType;
  loanCount: number;
  recoveryStage: RecoveryStage;
  priority: Priority;
  phone: string | null;
  /** null nghĩa là chưa giao cán bộ. */
  officerName: string | null;
  unitCode: string;
  totalOutstanding: number;
  overduePrincipal: number;
  maxDpd: number;
  lastContactAt: string | null;
  rowVersion: number;
}

export interface CaseFilePage {
  items: CaseFile[];
  page: number;
  size: number;
  totalItems: number;
}
