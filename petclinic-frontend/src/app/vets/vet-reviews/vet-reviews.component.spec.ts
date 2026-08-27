/* tslint:disable:no-unused-variable */

import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {ActivatedRoute, Router} from '@angular/router';
import {Observable, of} from 'rxjs/index';

import {VetReviewsComponent} from './vet-reviews.component';
import {VetService} from '../vet.service';
import {VetRating} from '../vet-rating';
import {Vet} from '../vet';
import {ActivatedRouteStub, RouterStub} from '../../testing/router-stubs';

const vet: Vet = { id: 1, firstName: 'James', lastName: 'Carter', specialties: [] };
const ratings: VetRating[] = [
  { id: 1, stars: 5, text: 'Excellent', authorName: 'Betty Davis' },
  { id: 2, stars: 3, text: 'OK', authorName: 'George Franklin' }
];

class VetServiceStub {
  getVetById(vetId: string): Observable<Vet> { return of(vet); }
  getRatings(vetId: string): Observable<VetRating[]> { return of(ratings); }
}

describe('VetReviewsComponent', () => {
  let component: VetReviewsComponent;
  let fixture: ComponentFixture<VetReviewsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [VetReviewsComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      imports: [FormsModule],
      providers: [
        {provide: VetService, useClass: VetServiceStub},
        {provide: Router, useClass: RouterStub},
        {provide: ActivatedRoute, useClass: ActivatedRouteStub}
      ]
    })
      .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VetReviewsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should load the vet and all of its ratings', () => {
    expect(component).toBeTruthy();
    expect(component.vet).toEqual(vet);
    expect(component.ratings).toEqual(ratings);
  });

  it('should render one row per review', () => {
    const rows = fixture.nativeElement.querySelectorAll('#vet_reviews tbody tr');
    expect(rows.length).toBe(2);
    expect(rows[0].textContent).toContain('Excellent');
    expect(rows[0].textContent).toContain('Betty Davis');
  });

  it('should navigate back to the vet list', () => {
    const router = fixture.debugElement.injector.get(Router) as unknown as RouterStub;
    spyOn(router, 'navigate');
    component.gotoVetList();
    expect(router.navigate).toHaveBeenCalledWith(['/vets']);
  });
});
