import {Component, OnInit} from '@angular/core';
import {Vet} from '../vet';
import {VetService} from '../vet.service';
import {Router} from '@angular/router';
import { finalize } from 'rxjs/operators';

type SortColumn = 'name' | 'rating';

@Component({
  selector: 'app-vet-list',
  templateUrl: './vet-list.component.html',
  styleUrls: ['./vet-list.component.css']
})
export class VetListComponent implements OnInit {
  vets: Vet[];
  errorMessage: string;
  responseStatus: number;
  isVetDataReceived: boolean = false;
  sortColumn: SortColumn = 'name';
  sortAscending: boolean = true;

  constructor(private vetService: VetService, private router: Router) {
    this.vets = [];
  }

  ngOnInit() {
    this.vetService.getVets().pipe(
      finalize(() => {
        this.isVetDataReceived = true;
      })
    ).subscribe(
      vets => this.vets = this.sortVets(vets),
      error => this.errorMessage = error as any);
  }

  deleteVet(vet: Vet) {
    this.vetService.deleteVet(vet.id.toString()).subscribe(
      response => {
        this.responseStatus = response;
        this.vets = this.vets.filter(currentItem => !(currentItem.id === vet.id));
      },
      error => this.errorMessage = error as any);
  }

  gotoHome() {
    this.router.navigate(['/welcome']);
  }

  addVet() {
    this.router.navigate(['/vets/add']);
  }

  editVet(vet: Vet) {
    this.router.navigate(['/vets', vet.id, 'edit']);
  }

  rateVet(vet: Vet) {
    this.router.navigate(['/vets', vet.id, 'rate']);
  }

  showReviews(vet: Vet) {
    this.router.navigate(['/vets', vet.id, 'reviews']);
  }

  sortByRating() {
    if (this.sortColumn === 'rating') {
      this.sortAscending = !this.sortAscending;
    } else {
      this.sortColumn = 'rating';
      this.sortAscending = false;
    }
    this.vets = this.sortVets(this.vets);
  }

  private sortVets(vets: Vet[]): Vet[] {
    const sorted = [...vets];
    if (this.sortColumn === 'rating') {
      sorted.sort((a, b) => {
        const ratingA = a.avgRating ?? -1;
        const ratingB = b.avgRating ?? -1;
        return this.sortAscending ? ratingA - ratingB : ratingB - ratingA;
      });
    }
    return sorted;
  }
}
