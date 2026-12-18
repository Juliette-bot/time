import { Component, inject, Type } from "@angular/core";
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from "@angular/forms";
import { Router, RouterLink } from "@angular/router";

@Component({
    selector: 'app-listingCreate',
    imports: [ReactiveFormsModule, RouterLink],
    templateUrl: './listing-create.html'
})

export class CreateListing {
    private readonly router = inject(Router);

    protected readonly fb = inject(NonNullableFormBuilder)

        form = this.fb.group({
        title: ['', [Validators.required, Validators.maxLength(255)]],
        description: ['', [Validators.required, Validators.maxLength(5000)]],
        type: ['offer' as Type, Validators.required],
        durationMinutes: this.fb.control<number | null>(null, [Validators.required, Validators.min(1)])
        })
      
}