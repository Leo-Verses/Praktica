import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { AuthGoogleService } from '../../services/auth-google';
import { ROLE_ACCESS_STRATEGIES, ClienteAccessStrategy } from '../../security/role-access.strategy';
import { LoginComponent } from './login';

describe('Login', () => {
  let component: LoginComponent;
  let fixture: ComponentFixture<LoginComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [
        provideRouter([]), provideHttpClient(), provideHttpClientTesting(),
        { provide: AuthGoogleService, useValue: {
          initConfiguration: () => {}, getProfile: () => null, getIdToken: () => null, login: () => {}
        } },
        { provide: ROLE_ACCESS_STRATEGIES, useClass: ClienteAccessStrategy, multi: true },
      ]
    }).compileComponents();
    fixture = TestBed.createComponent(LoginComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('debe crearse con las estrategias de acceso configuradas', () => {
    expect(component).toBeTruthy();
  });
});
