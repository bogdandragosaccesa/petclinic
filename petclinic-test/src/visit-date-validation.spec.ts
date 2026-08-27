import {test} from './support/trace-fixture';
import {clickAddVisitForFirstPet, openOwnerDetailPage} from './add-visit.dsl';
import {
  anOwnerWithAtLeastOnePetExists,
  expectAddVisitButtonDisabled,
  expectAddVisitButtonEnabled,
  expectNoVisitDateRangeError,
  expectVisitDateRangeError,
  fillVisitDate,
  moreThanOneYearInTheFuture,
  today,
  yesterday,
} from './visit-date-validation.dsl';

// A visit is an APPOINTMENT, not a historical record: the New Visit form must refuse
// any date before today, accept today itself, and refuse anything more than a year out.
// This deliberately supersedes #40, whose lower bound was the pet's birth date.
// These scenarios never submit, so they add no rows to the shared dev DB.

test('Add Visit rejects a date in the past', async ({page}) => {
  const {ownerId} = await anOwnerWithAtLeastOnePetExists();

  await openOwnerDetailPage(page, ownerId);
  await clickAddVisitForFirstPet(page, 'Add Visit');
  await fillVisitDate(page, yesterday());

  await expectVisitDateRangeError(page);
  await expectAddVisitButtonDisabled(page);
});

test('Add Visit accepts today', async ({page}) => {
  const {ownerId} = await anOwnerWithAtLeastOnePetExists();

  await openOwnerDetailPage(page, ownerId);
  await clickAddVisitForFirstPet(page, 'Add Visit');
  await fillVisitDate(page, today());

  await expectNoVisitDateRangeError(page);
  await expectAddVisitButtonEnabled(page);
});

test('Add Visit rejects a date more than 1 year in the future', async ({page}) => {
  const {ownerId} = await anOwnerWithAtLeastOnePetExists();

  await openOwnerDetailPage(page, ownerId);
  await clickAddVisitForFirstPet(page, 'Add Visit');
  await fillVisitDate(page, moreThanOneYearInTheFuture());

  await expectVisitDateRangeError(page);
  await expectAddVisitButtonDisabled(page);
});
