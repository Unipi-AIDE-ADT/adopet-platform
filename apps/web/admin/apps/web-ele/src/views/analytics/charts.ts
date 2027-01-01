import type { AnalyticsApi } from '#/api';

import { SIZES, SPECIES } from '#/constants/labels';
import { formatMonth, formatNumber } from '#/utils/format';

/** Each species keeps its colour in every chart. Colour-blind readers can tell them apart. */
const LIGHT = {
  bar: '#257de0',
  grid: '#e8e8e8',
  species: {
    DOG: '#257de0',
    CAT: '#f47230',
    RABBIT: '#00b894',
    BIRD: '#f2a600',
    OTHER: '#ee7fac',
  },
  surface: '#ffffff',
  text: '#666666',
};
const DARK: typeof LIGHT = {
  bar: '#338ced',
  grid: '#383838',
  species: {
    DOG: '#338ced',
    CAT: '#e76624',
    RABBIT: '#00a888',
    BIRD: '#d28e05',
    OTHER: '#e24d8b',
  },
  surface: '#1c1e23',
  text: '#9c9c9c',
};

/** The font of the page. */
const textStyle = { fontFamily: 'system-ui, sans-serif' };

/** The last months up to this one, as "2026-11". Months without adoptions must show too. */
function lastMonths(count: number) {
  const now = new Date();
  return Array.from({ length: count }, (_, index) =>
    new Date(
      Date.UTC(now.getUTCFullYear(), now.getUTCMonth() - count + 1 + index, 1),
    )
      .toISOString()
      .slice(0, 7),
  );
}

/** One column per month, one part per species. */
export function adoptionsChart(
  rows: AnalyticsApi.MonthlyAdoptions[],
  monthCount: number,
  dark: boolean,
) {
  const colors = dark ? DARK : LIGHT;
  const months = lastMonths(monthCount);
  const present = Object.keys(colors.species).filter((code) =>
    rows.some((row) => row.species === code),
  ) as AnalyticsApi.MonthlyAdoptions['species'][];
  return {
    grid: { bottom: 24, left: 0, right: 32, top: 48 },
    legend: {
      left: 0,
      textStyle: { color: colors.text },
      top: 0,
      type: 'scroll' as const, // stays on one line on a phone
    },
    series: present.map((species) => ({
      barMaxWidth: 28,
      color: colors.species[species],
      data: months.map(
        (month) =>
          rows.find((row) => row.month === month && row.species === species)
            ?.adoptions ?? 0,
      ),
      itemStyle: { borderColor: colors.surface, borderWidth: 1 },
      name: SPECIES[species],
      stack: 'adoptions',
      type: 'bar' as const,
    })),
    textStyle,
    tooltip: {
      axisPointer: { type: 'shadow' as const },
      trigger: 'axis' as const,
    },
    xAxis: {
      axisLabel: { color: colors.text },
      axisTick: { show: false },
      data: months.map((month) => formatMonth(month)),
      type: 'category' as const,
      z: 3, // the axis line stays above the bars
    },
    yAxis: {
      axisLabel: { color: colors.text },
      minInterval: 1,
      splitLine: { lineStyle: { color: colors.grid } },
      type: 'value' as const,
    },
  };
}

/** Horizontal bars with their value, longest first. */
function barChart(
  bars: { label: string; value: number }[],
  unit: string,
  dark: boolean,
) {
  const colors = dark ? DARK : LIGHT;
  return {
    grid: { bottom: 0, left: 0, right: 72, top: 0 },
    series: [
      {
        barMaxWidth: 20,
        color: colors.bar,
        data: bars.map((bar) => bar.value),
        itemStyle: { borderRadius: [0, 4, 4, 0] },
        label: {
          color: colors.text,
          formatter: ({ value }: { value?: unknown }) =>
            `${formatNumber(Number(value))}${unit}`,
          position: 'right' as const,
          show: true,
        },
        type: 'bar' as const,
      },
    ],
    textStyle,
    tooltip: {
      valueFormatter: (value: unknown) =>
        `${formatNumber(Number(value))}${unit}`,
    },
    xAxis: { show: false, type: 'value' as const },
    yAxis: {
      axisLabel: { color: colors.text },
      axisLine: { show: false },
      axisTick: { show: false },
      data: bars.map((bar) => bar.label),
      inverse: true,
      type: 'category' as const,
    },
  };
}

/** The height that a chart with this many horizontal bars needs. */
export function barChartHeight(count: number) {
  return Math.max(120, count * 36);
}

export function lengthOfStayChart(
  rows: AnalyticsApi.LengthOfStay[],
  dark: boolean,
) {
  return barChart(
    rows.map((row) => ({
      label: [SPECIES[row.species], row.size && SIZES[row.size]?.toLowerCase()]
        .filter(Boolean)
        .join(', '),
      value: row.averageDays,
    })),
    ' days',
    dark,
  );
}

export function outcomesChart(rows: AnalyticsApi.OutcomeCount[], dark: boolean) {
  return barChart(
    rows.map((row) => ({ label: row.outcome, value: row.count })),
    '',
    dark,
  );
}
