import {AfterViewInit, Component, OnInit, ViewChild} from '@angular/core';
import {OwnerService} from '../owner.service';
import {Owner} from '../owner';
import {Router} from '@angular/router';
import {MatSort} from '@angular/material/sort';
import {MatPaginator} from '@angular/material/paginator';
import {merge} from 'rxjs';
import {finalize, tap} from 'rxjs/operators';

@Component({
  selector: 'app-owner-list',
  templateUrl: './owner-list.component.html',
  styleUrls: ['./owner-list.component.css']
})
export class OwnerListComponent implements OnInit, AfterViewInit {
  displayedColumns: string[] = ['name', 'address', 'city', 'telephone', 'pets'];
  pageSizeOptions: number[] = [5, 10, 20];

  errorMessage: string;
  lastName = '';
  owners: Owner[] = [];
  isLoading = false;

  totalElements = 0;
  pageSize = 5;
  pageIndex = 0;

  @ViewChild(MatSort) sort: MatSort;
  @ViewChild(MatPaginator) paginator: MatPaginator;

  constructor(private router: Router, private ownerService: OwnerService) {
  }

  ngOnInit() {
    this.loadOwners();
  }

  ngAfterViewInit() {
    this.sort.sortChange.subscribe(() => this.paginator.pageIndex = 0);

    merge(this.sort.sortChange, this.paginator.page)
      .pipe(tap(() => this.loadOwners()))
      .subscribe();
  }

  loadOwners() {
    this.isLoading = true;
    const sortActive = this.sort ? this.sort.active : undefined;
    const sortDirection = this.sort ? this.sort.direction : '';
    const sort = sortActive && sortDirection ? `${sortActive},${sortDirection}` : undefined;

    this.ownerService.getOwnerPage({
      lastName: this.lastName,
      page: this.paginator ? this.paginator.pageIndex : this.pageIndex,
      size: this.paginator ? this.paginator.pageSize : this.pageSize,
      sort
    }).pipe(
      finalize(() => {
        this.isLoading = false;
      })
    ).subscribe(
      page => {
        this.owners = page.content;
        this.totalElements = page.totalElements;
        this.pageIndex = page.number;
        this.pageSize = page.size;
      },
      error => this.errorMessage = error as any);
  }

  onSelect(owner: Owner) {
    this.router.navigate(['/owners', owner.id]);
  }

  addOwner() {
    this.router.navigate(['/owners/add']);
  }

  searchByLastName(lastName: string) {
    this.lastName = lastName;
    if (this.paginator) {
      this.paginator.pageIndex = 0;
    }
    this.loadOwners();
  }
}
