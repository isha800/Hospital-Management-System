import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BloodDonor } from './blood-donor';

describe('BloodDonor', () => {
  let component: BloodDonor;
  let fixture: ComponentFixture<BloodDonor>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BloodDonor]
    })
    .compileComponents();

    fixture = TestBed.createComponent(BloodDonor);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
