import type { AnimalApi } from './animal';

import { requestClient } from '#/api/request';

export namespace AnalyticsApi {
  /** Staff see their own shelter. Admins see all shelters, or the one in shelterId. */
  export interface Scope {
    role: 'admin' | 'staff';
    shelterId?: string;
  }

  /** The API keeps a report for an hour; computedAt says when it was made. */
  export interface Report<T> {
    computedAt: string;
    rows: T[];
  }

  /** month: "2026-11" */
  export interface MonthlyAdoptions {
    adoptions: number;
    month: string;
    species: AnimalApi.Species;
  }

  export interface LengthOfStay {
    averageDays: number;
    size: AnimalApi.Size | null;
    species: AnimalApi.Species;
    stays: number;
  }

  export interface OutcomeCount {
    count: number;
    outcome: string;
  }

  /** approvalRate: 0.62 means 62%. */
  export interface ApprovalRate {
    approvalRate: number;
    approved: number;
    averageHoursToDecision: null | number;
    decided: number;
    shelterId: string;
    shelterName: string;
  }
}

function getReport<T>(
  name: string,
  { role, shelterId }: AnalyticsApi.Scope,
  months?: number,
) {
  return requestClient.get<AnalyticsApi.Report<T>>(
    `/${role}/analytics/${name}`,
    { params: { months, shelterId } },
  );
}

export function getAdoptionsPerMonthApi(
  scope: AnalyticsApi.Scope,
  months: number,
) {
  return getReport<AnalyticsApi.MonthlyAdoptions>(
    'adoptions-per-month',
    scope,
    months,
  );
}

export function getLengthOfStayApi(scope: AnalyticsApi.Scope) {
  return getReport<AnalyticsApi.LengthOfStay>('length-of-stay', scope);
}

export function getOutcomesApi(scope: AnalyticsApi.Scope) {
  return getReport<AnalyticsApi.OutcomeCount>('outcomes', scope);
}

export function getApprovalRatesApi(scope: AnalyticsApi.Scope) {
  return getReport<AnalyticsApi.ApprovalRate>('approval-rate', scope);
}
