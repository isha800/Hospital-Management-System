import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AiSymptomChecker } from './ai-symptom-checker';

describe('AiSymptomChecker', () => {
  let component: AiSymptomChecker;
  let fixture: ComponentFixture<AiSymptomChecker>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AiSymptomChecker]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AiSymptomChecker);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
