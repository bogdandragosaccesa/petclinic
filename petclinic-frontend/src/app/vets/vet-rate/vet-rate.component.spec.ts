/* tslint:disable:no-unused-variable */

import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {ActivatedRoute, Router} from '@angular/router';
import {Observable, of} from 'rxjs/index';

import {VetRateComponent} from './vet-rate.component';
import {VetService} from '../vet.service';
import {VetRating} from '../vet-rating';
import {ActivatedRouteStub, RouterStub} from '../../testing/router-stubs';

class VetServiceStub {
  lastVetId: string;
  lastRating: VetRating;

  addRating(vetId: string, rating: VetRating): Observable<VetRating> {
    this.lastVetId = vetId;
    this.lastRating = rating;
    return of(rating);
  }
}

describe('VetRateComponent', () => {
  let component: VetRateComponent;
  let fixture: ComponentFixture<VetRateComponent>;
  let vetService: VetServiceStub;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [VetRateComponent],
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
    fixture = TestBed.createComponent(VetRateComponent);
    component = fixture.componentInstance;
    vetService = fixture.debugElement.injector.get(VetService) as unknown as VetServiceStub;
    fixture.detectChanges();
  });

  it('should create and read the vet id from the route', () => {
    expect(component).toBeTruthy();
    expect(component.vetId).toBe(1 as any);
    expect(component.rating.stars).toBe(0);
  });

  it('should select stars', () => {
    component.selectStars(4);
    expect(component.rating.stars).toBe(4);
  });

  it('should submit the rating for the vet and go back to the list', () => {
    const router = fixture.debugElement.injector.get(Router) as unknown as RouterStub;
    spyOn(router, 'navigate');

    component.selectStars(5);
    component.rating.authorName = 'Betty Davis';
    component.rating.text = 'Excellent with anxious dogs.';
    component.onSubmit();

    expect(vetService.lastVetId).toBe(component.vetId);
    expect(vetService.lastRating.stars).toBe(5);
    expect(vetService.lastRating.authorName).toBe('Betty Davis');
    expect(router.navigate).toHaveBeenCalledWith(['/vets']);
  });
});
