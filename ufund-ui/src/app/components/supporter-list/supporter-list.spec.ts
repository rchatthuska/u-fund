import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SupporterList } from './supporter-list';

describe('SupporterList', () => {
  let component: SupporterList;
  let fixture: ComponentFixture<SupporterList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SupporterList],
    }).compileComponents();

    fixture = TestBed.createComponent(SupporterList);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
