/* tslint:disable:no-unused-variable */

import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {VetListComponent} from './vet-list.component';
import {FormsModule} from '@angular/forms';
import {VetService} from '../vet.service';
import {ActivatedRoute, Router} from '@angular/router';
import {ActivatedRouteStub, RouterStub} from '../../testing/router-stubs';
import {Vet} from '../vet';
import {Observable, of} from 'rxjs/index';

const vets: Vet[] = [
  { id: 1, firstName: 'James', lastName: 'Carter', specialties: [], avgRating: 3, ratingCount: 2 },
  { id: 2, firstName: 'Helen', lastName: 'Leary', specialties: [], avgRating: 4.5, ratingCount: 4 },
  { id: 3, firstName: 'Linda', lastName: 'Douglas', specialties: [], ratingCount: 0 }
];

class VetServiceStub {
  getVets(): Observable<Vet[]> { return of(vets); }
  deleteVet(id: string): Observable<number> { return of(200); }
}

describe('VetListComponent', () => {
  let component: VetListComponent;
  let fixture: ComponentFixture<VetListComponent>;
  let vetService: VetService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [VetListComponent],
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
    fixture = TestBed.createComponent(VetListComponent);
    component = fixture.componentInstance;
    vetService = fixture.debugElement.injector.get(VetService);
    fixture.detectChanges();
  });

  it('should create and load vets', () => {
    expect(component).toBeTruthy();
    expect(component.vets).toEqual(vets);
    expect(component.isVetDataReceived).toBeTrue();
  });

  it('should delete vet from list', () => {
    component.vets = [...vets];
    component.deleteVet(vets[0]);
    expect(component.vets.length).toBe(2);
    expect(component.vets[0].id).toBe(2);
  });

  it('should navigate to home', () => {
    const router = fixture.debugElement.injector.get(Router) as unknown as RouterStub;
    spyOn(router, 'navigate');
    component.gotoHome();
    expect(router.navigate).toHaveBeenCalledWith(['/welcome']);
  });

  it('should navigate to add vet', () => {
    const router = fixture.debugElement.injector.get(Router) as unknown as RouterStub;
    spyOn(router, 'navigate');
    component.addVet();
    expect(router.navigate).toHaveBeenCalledWith(['/vets/add']);
  });

  it('should navigate to edit vet', () => {
    const router = fixture.debugElement.injector.get(Router) as unknown as RouterStub;
    spyOn(router, 'navigate');
    component.editVet(vets[0]);
    expect(router.navigate).toHaveBeenCalledWith(['/vets', 1, 'edit']);
  });

  it('should navigate to rate vet', () => {
    const router = fixture.debugElement.injector.get(Router) as unknown as RouterStub;
    spyOn(router, 'navigate');
    component.rateVet(vets[0]);
    expect(router.navigate).toHaveBeenCalledWith(['/vets', 1, 'rate']);
  });

  it('should navigate to the reviews of a vet', () => {
    const router = fixture.debugElement.injector.get(Router) as unknown as RouterStub;
    spyOn(router, 'navigate');
    component.showReviews(vets[1]);
    expect(router.navigate).toHaveBeenCalledWith(['/vets', 2, 'reviews']);
  });

  it('should sort by rating descending on first click, unrated last', () => {
    component.sortByRating();
    expect(component.sortColumn).toBe('rating');
    expect(component.sortAscending).toBeFalse();
    expect(component.vets.map(v => v.id)).toEqual([2, 1, 3]);
  });

  it('should flip to ascending on a second click', () => {
    component.sortByRating();
    component.sortByRating();
    expect(component.sortAscending).toBeTrue();
    expect(component.vets.map(v => v.id)).toEqual([3, 1, 2]);
  });
});
