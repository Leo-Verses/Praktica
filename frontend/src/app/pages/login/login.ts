import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthGoogleService } from '../../services/auth-google';
import { API_URL } from '../../config/api.config';
import { RoleAccessRegistry } from '../../security/role-access.strategy';
import { ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, RouterLink, HttpClientModule, CommonModule],
  templateUrl: './login.html',
  styleUrls: ['./login.css']
})
export class LoginComponent {
  credentials = { email: '', password: '' };
  mostrarModal = false;
  reset = { email: '', newPassword: '', confirmPassword: '' };
  resetToken = '';
  solicitandoRecuperacion = false;

  constructor(
    private http: HttpClient,
    private router: Router,
    private authGoogle: AuthGoogleService,
    private roleAccess: RoleAccessRegistry,
    private route: ActivatedRoute
  ) {}

  onLogin() {
    this.http.post(`${API_URL}/api/usuarios/login`, this.credentials)
      .subscribe({
        next: (response: any) => {
          localStorage.setItem('usuario', JSON.stringify({
            idUsuario: response.idUsuario,
            email: response.email,
            nombre: response.nombre,
            apellido: response.apellido,
            rol: response.rol,
            token: response.token
          }));

          
          const strategy = this.roleAccess.forRole(response.rol);
          if (strategy) {
            this.router.navigate([strategy.homeRoute]);
          } else {
            alert('No tienes permisos para acceder a esta área.');
            localStorage.removeItem('usuario');
            this.credentials.password = '';
          }

        },
        error: (err) => {
          console.error('Error login:', err);
          alert('Credenciales incorrectas o error al iniciar sesión');
          this.credentials.password = '';
        }
      });
  }


  loginGoogle() {
    this.authGoogle.login();
  }

  handleGoogleLogin() {
    this.authGoogle.initConfiguration();
    const profile = this.authGoogle.getProfile();
    const idToken = this.authGoogle.getIdToken();

    if (!profile || !idToken) {
      console.log('#2 No hay token de Google');
      return;
    }

    this.http.post(`${API_URL}/api/usuarios/google`, { idToken })
      .subscribe({
        next: (res: any) => {
          localStorage.setItem('usuario', JSON.stringify({
            idUsuario: res.idUsuario,
            email: res.email,
            nombre: res.nombre,
            apellido: res.apellido,
            rol: res.rol,
            token: res.token
          }));
          const strategy = this.roleAccess.forRole(res.rol);
          if (strategy) {
            this.router.navigate([strategy.homeRoute]);
          } else {
            localStorage.removeItem('usuario');
            alert('El rol recibido no está habilitado.');
          }
        },
        error: (err) => {
          console.error('Error login Google:', err);
          alert('No se pudo iniciar sesión con Google');
        }
      });
  }


  abrirModal() { this.mostrarModal = true; }
  cerrarModal() { this.mostrarModal = false; }

  solicitarRecuperacion() {
    if (!this.reset.email.trim()) return;
    this.solicitandoRecuperacion = true;
    this.http.post(`${API_URL}/api/usuarios/solicitar-recuperacion`, { email: this.reset.email.trim() })
      .subscribe({
        next: () => {
          this.solicitandoRecuperacion = false;
          alert('Si el correo está registrado, recibirás un enlace para restablecer la contraseña.');
          this.cerrarModal();
        },
        error: (err) => {
          this.solicitandoRecuperacion = false;
          alert(err.error?.error || 'No se pudo solicitar la recuperación.');
        }
      });
  }

  cambiarPassword() {
    if (!this.resetToken) {
      alert('Solicita primero un enlace de recuperación por correo.');
      return;
    }
    if (this.reset.newPassword !== this.reset.confirmPassword) {
      alert('Las contraseñas no coinciden.');
      return;
    }
    if (this.reset.newPassword.length < 12) {
      alert('La contraseña debe tener al menos 12 caracteres.');
      return;
    }

    const payload = { token: this.resetToken, nuevaContrasena: this.reset.newPassword };
    this.http.put(`${API_URL}/api/usuarios/recuperar-contrasena`, payload)
      .subscribe({
        next: () => {
          alert('Contraseña cambiada correctamente. Inicia sesión con la nueva contraseña.');
          this.resetToken = '';
          this.reset.newPassword = '';
          this.reset.confirmPassword = '';
          this.cerrarModal();
          this.router.navigate(['/login'], { replaceUrl: true });
        },
        error: (err) => {
          alert(err.error?.error || 'Enlace inválido o error al cambiar la contraseña');
        }
      });
  }

  ngOnInit() {
    const fragment = this.route.snapshot.fragment || '';
    this.resetToken = fragment.startsWith('reset_token=') ? decodeURIComponent(fragment.substring(12)) : '';
    if (this.resetToken) this.mostrarModal = true;
    setTimeout(() => {
      this.handleGoogleLogin();
    }, 500);
  }
}
