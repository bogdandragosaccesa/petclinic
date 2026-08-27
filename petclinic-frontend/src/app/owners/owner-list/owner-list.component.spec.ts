/* tslint:disable:no-unused-variable */

import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';
import {By} from '@angular/platform-browser';
import {DebugElement, NO_ERRORS_SCHEMA} from '@angular/core';

import {OwnerListComponent} from './owner-list.component';
import {FormsModule} from '@angular/forms';
import {ActivatedRoute} from '@angular/router';
import { OwnerService, OwnerPage } from '../owner.service';
import {Owner} from '../owner';
import {Observable, of} from 'rxjs';
import {RouterTestingModule} from '@angular/router/testing';
import {CommonModule} from '@angular/common';
import {PartsModule} from '../../parts/parts.module';
import {ActivatedRouteStub} from '../../testing/router-stubs';
import {OwnerDetailComponent} from '../owner-detail/owner-detail.component';
import {OwnersModule} from '../owners.module';
import {DummyComponent} from '../../testing/dummy.component';
import {OwnerAddComponent} from '../owner-add/owner-add.component';
import {OwnerEditComponent} from '../owner-edit/owner-edit.component';
import {NoopAnimationsModule} from '@angular/platform-browser/animations';
import Spy = jasmine.Spy;


class OwnerServiceStub {
  getOwnerPage(request: any): Observable<OwnerPage> {
    return of({content: [], totalElements: 0, totalPages: 0, number: 0, size: request.size});
  }
}

describe('OwnerListComponent', () => {

  let component: OwnerListComponent;
  let fixture: ComponentFixture<OwnerListComponent>;
  let ownerService = new OwnerServiceStub();
  let getOwnerPageSpy: Spy;
  let de: DebugElement;
  let el: HTMLElement;


  const testOwner: Owner = {
    id: 1,
    firstName: 'George',
    lastName: 'Franklin',
    address: '110 W. Liberty St.',
    city: 'Madison',
    telephone: '6085551023',
    pets: []
  };
  let testOwners: Owner[];
  let testPage: OwnerPage;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [DummyComponent],
      schemas: [NO_ERRORS_SCHEMA],
      imports: [CommonModule, FormsModule, PartsModule, OwnersModule, NoopAnimationsModule,
        RouterTestingModule.withRoutes(
          [{path: 'owners', component: OwnerListComponent},
            {path: 'owners/add', component: OwnerAddComponent},
            {path: 'owners/:id', component: OwnerDetailComponent},
            {path: 'owners/:id/edit', component: OwnerEditComponent}
          ])],
      providers: [
        {provide: OwnerService, useValue: ownerService},
        {provide: ActivatedRoute, useClass: ActivatedRouteStub}
      ]
    })
      .compileComponents();
  }));

  beforeEach(() => {
    testOwners = [testOwner];
    testPage = {content: testOwners, totalElements: 1, totalPages: 1, number: 0, size: 5};

    fixture = TestBed.createComponent(OwnerListComponent);
    component = fixture.componentInstance;
    ownerService = fixture.debugElement.injector.get(OwnerService);
    getOwnerPageSpy = spyOn(ownerService, 'getOwnerPage')
      .and.returnValue(of(testPage));

  });

  it('should create OwnerListComponent', () => {
    expect(component).toBeTruthy();
  });

  it('should call ngOnInit() method', () => {
    fixture.detectChanges();
    expect(getOwnerPageSpy.calls.any()).toBe(true, 'getOwnerPage called');
  });


  it(' should show full name after loadOwners observable (async) ', waitForAsync(() => {
    fixture.detectChanges();
    fixture.whenStable().then(() => { // wait for async loadOwners
      fixture.detectChanges();        // update view with name
      de = fixture.debugElement.query(By.css('.ownerFullName'));
      el = de.nativeElement;
      expect(el.innerText).toContain(testOwner.firstName.toString());
      expect(el.innerText).toContain(testOwner.lastName.toString());
    });
  }));

  it('searchByLastName should reset to first page and reload with the given last name', () => {
    fixture.detectChanges();
    getOwnerPageSpy.calls.reset();

    component.searchByLastName('Fr');

    expect(component.lastName).toBe('Fr');
    expect(getOwnerPageSpy).toHaveBeenCalled();
    const request = getOwnerPageSpy.calls.mostRecent().args[0];
    expect(request.lastName).toBe('Fr');
    expect(request.page).toBe(0);
  });

  it('loadOwners should populate owners and paging metadata from the response', waitForAsync(() => {
    fixture.detectChanges();
    fixture.whenStable().then(() => {
      expect(component.owners).toEqual(testOwners);
      expect(component.totalElements).toBe(1);
      expect(component.pageSize).toBe(5);
    });
  }));

  it('offers page sizes 5, 10 and 20', () => {
    expect(component.pageSizeOptions).toEqual([5, 10, 20]);
  });

});
