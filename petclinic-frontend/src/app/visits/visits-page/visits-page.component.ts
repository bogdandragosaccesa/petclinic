import {Component, OnInit} from '@angular/core';
import {finalize} from 'rxjs/operators';
import {VisitService} from '../visit.service';
import {Visit} from '../visit';

const DEFAULT_PAGE_SIZE = 10;

@Component({
  selector: 'app-visits-page',
  templateUrl: './visits-page.component.html',
  styleUrls: ['./visits-page.component.css'],
})
export class VisitsPageComponent implements OnInit {
  visits: Visit[] = [];
  errorMessage: string;
  isDataReceived = false;

  pageSize = DEFAULT_PAGE_SIZE;
  currentPage = 0;
  totalPages = 0;
  totalElements = 0;

  constructor(private visitService: VisitService) {}

  ngOnInit(): void {
    this.loadPage(0);
  }

  loadPage(page: number): void {
    this.isDataReceived = false;
    this.visitService.getVisits(page, this.pageSize)
      .pipe(finalize(() => { this.isDataReceived = true; }))
      .subscribe(
        result => {
          this.visits = [...result.content].sort((a, b) => b.date.localeCompare(a.date));
          this.currentPage = result.number;
          this.totalPages = result.totalPages;
          this.totalElements = result.totalElements;
        },
        error => this.errorMessage = error as any,
      );
  }

  get isFirstPage(): boolean {
    return this.currentPage <= 0;
  }

  get isLastPage(): boolean {
    return this.currentPage >= this.totalPages - 1;
  }

  previousPage(): void {
    if (!this.isFirstPage) {
      this.loadPage(this.currentPage - 1);
    }
  }

  nextPage(): void {
    if (!this.isLastPage) {
      this.loadPage(this.currentPage + 1);
    }
  }
}
