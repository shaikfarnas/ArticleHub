import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AppUserService } from '../services/app-user.service';
import { NgxUiLoaderService } from 'ngx-ui-loader';
import { ThemeService } from '../services/theme.service';
import { SnackbarService } from '../services/snackbar.service';
import { GlobalConstants } from '../shared/global-constants';


@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent  implements OnInit{

  loginForm: any=FormGroup;
  responseMessage:any;
  constructor(private formBuilder:FormBuilder,
    private router:Router,
    private appuserService:AppUserService,
    private ngxService:NgxUiLoaderService,
    private snackbarService: SnackbarService,
    public themeService:ThemeService
  ) { }

  ngOnInit(): void {
    this.loginForm = this.formBuilder.group({
      email: [null, [Validators.required, Validators.pattern(GlobalConstants.emailRegex)]],
      password: [null, [Validators.required]]
    });

  }
  handleSubmit() {
    this.ngxService.start();
    const formData = this.loginForm.value;

    this.appuserService.login({
        email: formData.email.toLowerCase().trim(),
        password: formData.password
    }).subscribe({
        next: (response: any) => {
            this.ngxService.stop();
            if (response?.token) {
                localStorage.setItem('token', response.token);
                this.router.navigate(['/articleHub/dashboard']);
            }
        },
        error: (error) => {
            this.ngxService.stop();
            let errorMessage = GlobalConstants.genericError;

            if (error.status === 401) {
                errorMessage = "Invalid email or password";
            } else if (error.status === 403) {
                errorMessage = "Your account is pending admin approval. Please wait.";
            }

            this.snackbarService.openSnackBar(errorMessage, 'error');
        }
    });
}

  onBack(){
    this.router.navigate(['/']);
  }

}
/* jaya:123
   test1:test
   Ruksana:ruksana*/