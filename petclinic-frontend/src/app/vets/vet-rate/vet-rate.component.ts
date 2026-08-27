import {Component, OnInit} from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import {VetService} from '../vet.service';
import {VetRating} from '../vet-rating';

@Component({
  selector: 'app-vet-rate',
  templateUrl: './vet-rate.component.html',
  styleUrls: ['./vet-rate.component.css']
})
export class VetRateComponent implements OnInit {
  vetId: string;
  rating: VetRating;
  errorMessage: string;
  stars: number[] = [1, 2, 3, 4, 5];

  constructor(private route: ActivatedRoute, private vetService: VetService, private router: Router) {
    this.rating = {stars: 0, authorName: '', text: ''} as VetRating;
  }

  ngOnInit() {
    this.vetId = this.route.snapshot.params.id;
  }

  selectStars(stars: number) {
    this.rating.stars = stars;
  }

  onSubmit() {
    this.vetService.addRating(this.vetId, this.rating).subscribe(
      () => this.gotoVetList(),
      error => this.errorMessage = error as any
    );
  }

  gotoVetList() {
    this.router.navigate(['/vets']);
  }
}
