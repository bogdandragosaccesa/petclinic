import {expect, Page} from '@playwright/test';
import axios from 'axios';

// Sentences for visit-date-validation.spec.ts. A visit is an APPOINTMENT: the New Visit
// form must refuse anything before today and anything more than a year out. (This
// deliberately supersedes #40, whose lower bound was the pet's birth date.)
// Reuses the page-navigation sentences from add-visit.dsl.ts.

const API_BASE = process.env.API_BASE_URL || 'http://localhost:8080/api';

export interface OwnerWithPet {
  ownerId: number;
}

export async function anOwnerWithAtLeastOnePetExists(): Promise<OwnerWithPet> {
  const {data: owners} = await axios.get(`${API_BASE}/owners`, {timeout: 10_000});
  const ownerWithPet = owners.find((o: any) => Array.isArray(o.pets) && o.pets.length > 0);
  if (!ownerWithPet) {
    throw new Error('No owner with a pet found in the system; cannot run visit-date-validation scenario');
  }
  return {ownerId: ownerWithPet.id};
}

function toIsoDate(date: Date): string {
  return date.toISOString().slice(0, 10);
}

export function yesterday(): string {
  const date = new Date();
  date.setDate(date.getDate() - 1);
  return toIsoDate(date);
}

export function today(): string {
  return toIsoDate(new Date());
}

export function moreThanOneYearInTheFuture(): string {
  const date = new Date();
  date.setFullYear(date.getFullYear() + 1);
  date.setDate(date.getDate() + 1);
  return toIsoDate(date);
}

export async function fillVisitDate(page: Page, date: string): Promise<void> {
  await page.locator('input[name="date"]').fill(date);
  await page.locator('input#description').fill(`Out-of-range date check ${Date.now()}`);
  // move focus off the date field so it is marked "dirty" and its validators run
  await page.locator('input#description').click();
}

export async function expectAddVisitButtonDisabled(page: Page): Promise<void> {
  await expect(page.locator('button[type="submit"]:has-text("Add Visit")')).toBeDisabled();
}

export async function expectAddVisitButtonEnabled(page: Page): Promise<void> {
  await expect(page.locator('button[type="submit"]:has-text("Add Visit")')).toBeEnabled();
}

export async function expectVisitDateRangeError(page: Page): Promise<void> {
  await expect(
    page.locator('.help-block', {hasText: /cannot be in the past|more than 1 year in the future/})
  ).toBeVisible({timeout: 10_000});
}

export async function expectNoVisitDateRangeError(page: Page): Promise<void> {
  await expect(
    page.locator('.help-block', {hasText: /cannot be in the past|more than 1 year in the future/})
  ).toHaveCount(0);
}
