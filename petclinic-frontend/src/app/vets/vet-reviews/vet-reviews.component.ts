import {Component, OnInit} from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import {VetService} from '../vet.service';
import {VetRating} from '../vet-rating';
import {Vet} from '../vet';

@Component({
  selector: 'app-vet-reviews',
  templateUrl: './vet-reviews.component.html',
  styleUrls: ['./vet-reviews.component.css']
})
export class VetReviewsComponent implements OnInit {
  vetId: string;
  vet: Vet;
  ratings: VetRating[] = [];
  errorMessage: string;

  constructor(private route: ActivatedRoute, private vetService: VetService, private router: Router) {
  }

  ngOnInit() {
    this.vetId = this.route.snapshot.params.id;
    this.vetService.getVetById(this.vetId).subscribe(
      vet => this.vet = vet,
      error => this.errorMessage = error as any);
    this.vetService.getRatings(this.vetId).subscribe(
      ratings => this.ratings = ratings,
      error => this.errorMessage = error as any);
  }

  gotoVetList() {
    this.router.navigate(['/vets']);
  }
}
