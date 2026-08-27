import {test} from './support/trace-fixture';
import {clickAddVisitForFirstPet, openOwnerDetailPage} from './add-visit.dsl';
import {
  anOwnerWithAtLeastOnePetExists,
  dayBeforeBirth,
  expectAddVisitButtonDisabled,
  expectVisitDateRangeError,
  fillVisitDate,
  moreThanOneYearInTheFuture,
} from './visit-date-validation.dsl';

// Bug #40: the New Visit form accepted any date, including ones that predate the
// pet's birth or sit more than a year out. These scenarios must fail while the bug
// is present, and pass once the date is restricted to [pet.birthDate, today + 1y].

test('Add Visit rejects a date before the pet was born', async ({page}) => {
  const {ownerId, petBirthDate} = await anOwnerWithAtLeastOnePetExists();

  await openOwnerDetailPage(page, ownerId);
  await clickAddVisitForFirstPet(page, 'Add Visit');
  await fillVisitDate(page, dayBeforeBirth(petBirthDate));

  await expectVisitDateRangeError(page);
  await expectAddVisitButtonDisabled(page);
});

test('Add Visit rejects a date more than 1 year in the future', async ({page}) => {
  const {ownerId} = await anOwnerWithAtLeastOnePetExists();

  await openOwnerDetailPage(page, ownerId);
  await clickAddVisitForFirstPet(page, 'Add Visit');
  await fillVisitDate(page, moreThanOneYearInTheFuture());

  await expectVisitDateRangeError(page);
  await expectAddVisitButtonDisabled(page);
});
