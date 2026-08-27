import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {Observable, of} from 'rxjs';
import {RouterTestingModule} from '@angular/router/testing';
import {CommonModule} from '@angular/common';
import {By} from '@angular/platform-browser';

import {VisitsPageComponent} from './visits-page.component';
import {VisitService, Page} from '../visit.service';
import {Visit} from '../visit';

class VisitServiceStub {
  getVisits(page: number = 0, size: number = 10): Observable<Page<Visit>> {
    return of();
  }
}

function pageOf(visits: Visit[], number = 0, totalPages = 1, totalElements = visits.length): Page<Visit> {
  return {content: visits, number, totalPages, totalElements, size: 10};
}

describe('VisitsPageComponent', () => {
  let component: VisitsPageComponent;
  let fixture: ComponentFixture<VisitsPageComponent>;
  let visitService: VisitServiceStub;

  const visits: Visit[] = [
    {
      id: 1, date: '2024-01-15', description: 'rabies shot', pet: null as any,
      petId: 7, petName: 'Leo', ownerId: 1, ownerFirstName: 'George', ownerLastName: 'Franklin',
    },
    {
      id: 2, date: '2025-06-04', description: 'checkup', pet: null as any,
      petId: 8, petName: 'Basil', ownerId: 2, ownerFirstName: 'Betty', ownerLastName: 'Davis',
    },
    {
      id: 3, date: '2023-09-10', description: 'spayed', pet: null as any,
      petId: 7, petName: 'Leo', ownerId: 1, ownerFirstName: 'George', ownerLastName: 'Franklin',
    },
  ];

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [VisitsPageComponent],
      schemas: [NO_ERRORS_SCHEMA],
      imports: [CommonModule, RouterTestingModule],
      providers: [{provide: VisitService, useClass: VisitServiceStub}],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VisitsPageComponent);
    component = fixture.componentInstance;
    visitService = TestBed.inject(VisitService) as unknown as VisitServiceStub;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('loads and sorts visits descending by date', waitForAsync(() => {
    spyOn(visitService, 'getVisits').and.returnValue(of(pageOf(visits)));
    fixture.detectChanges();
    fixture.whenStable().then(() => {
      const dates = component.visits.map(v => v.date);
      expect(dates).toEqual(['2025-06-04', '2024-01-15', '2023-09-10']);
    });
  }));

  it('shows "No visits found." when service returns empty list', waitForAsync(() => {
    spyOn(visitService, 'getVisits').and.returnValue(of(pageOf([], 0, 0, 0)));
    fixture.detectChanges();
    fixture.whenStable().then(() => {
      fixture.detectChanges();
      const empty = fixture.debugElement.query(By.css('.no-visits'));
      expect(empty.nativeElement.textContent).toContain('No visits found.');
    });
  }));

  it('renders owner cell as a link to /owners/{ownerId}', waitForAsync(() => {
    spyOn(visitService, 'getVisits').and.returnValue(of(pageOf(visits)));
    fixture.detectChanges();
    fixture.whenStable().then(() => {
      fixture.detectChanges();
      const links = fixture.debugElement.queryAll(By.css('a.owner-link'));
      expect(links.length).toBe(visits.length);
      expect(links[0].attributes['ng-reflect-router-link'] || links[0].nativeElement.getAttribute('href'))
        .toContain('/owners/');
    });
  }));

  it('disables Previous and enables Next on the first of multiple pages', waitForAsync(() => {
    spyOn(visitService, 'getVisits').and.returnValue(of(pageOf(visits, 0, 3, 25)));
    fixture.detectChanges();
    fixture.whenStable().then(() => {
      fixture.detectChanges();
      const prevBtn = fixture.debugElement.query(By.css('#prevPageBtn')).nativeElement;
      const nextBtn = fixture.debugElement.query(By.css('#nextPageBtn')).nativeElement;
      expect(prevBtn.disabled).toBeTrue();
      expect(nextBtn.disabled).toBeFalse();
    });
  }));

  it('disables Next and enables Previous on the last page', waitForAsync(() => {
    spyOn(visitService, 'getVisits').and.returnValue(of(pageOf(visits, 2, 3, 25)));
    fixture.detectChanges();
    fixture.whenStable().then(() => {
      fixture.detectChanges();
      const prevBtn = fixture.debugElement.query(By.css('#prevPageBtn')).nativeElement;
      const nextBtn = fixture.debugElement.query(By.css('#nextPageBtn')).nativeElement;
      expect(prevBtn.disabled).toBeFalse();
      expect(nextBtn.disabled).toBeTrue();
    });
  }));

  it('disables both controls when there is only one page', waitForAsync(() => {
    spyOn(visitService, 'getVisits').and.returnValue(of(pageOf(visits, 0, 1, visits.length)));
    fixture.detectChanges();
    fixture.whenStable().then(() => {
      fixture.detectChanges();
      const prevBtn = fixture.debugElement.query(By.css('#prevPageBtn')).nativeElement;
      const nextBtn = fixture.debugElement.query(By.css('#nextPageBtn')).nativeElement;
      expect(prevBtn.disabled).toBeTrue();
      expect(nextBtn.disabled).toBeTrue();
    });
  }));

  it('nextPage() requests the following page', waitForAsync(() => {
    const spy = spyOn(visitService, 'getVisits').and.returnValue(of(pageOf(visits, 0, 3, 25)));
    fixture.detectChanges();
    fixture.whenStable().then(() => {
      spy.and.returnValue(of(pageOf(visits, 1, 3, 25)));
      component.nextPage();
      expect(spy).toHaveBeenCalledWith(1, 10);
      expect(component.currentPage).toBe(1);
    });
  }));

  it('previousPage() does nothing on the first page', waitForAsync(() => {
    const spy = spyOn(visitService, 'getVisits').and.returnValue(of(pageOf(visits, 0, 3, 25)));
    fixture.detectChanges();
    fixture.whenStable().then(() => {
      spy.calls.reset();
      component.previousPage();
      expect(spy).not.toHaveBeenCalled();
    });
  }));
});
