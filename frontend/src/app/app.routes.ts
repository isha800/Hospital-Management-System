import { RouterModule, Routes } from '@angular/router';
import { Login } from './components/login/login';
import { Dashboard } from './components/dashboard/dashboard';
import { Doctor } from './components/doctor/doctor';
import { Patient } from './components/patient/patient';
import { NgModule } from '@angular/core';
import { Appointment } from './components/appointment/appointment';
import { MyProfile } from './components/my-profile/my-profile';
import { ForgotPasswordComponent } from './components/forgot-password.component/forgot-password.component';
import { AuthGuard } from './components/auth-guard';
import { BloodDonor } from './components/blood-donor/blood-donor';
import { ResetPassword } from './components/reset-password/reset-password';
import { PatientDashboard } from './components/patient-dashboard/patient-dashboard';
import { AiSymptomChecker } from './components/ai-symptom-checker/ai-symptom-checker';
import { Home } from './components/home/home';
import { DoctorHome } from './doctor-dashboard/doctor-home/doctor-home';

export const routes: Routes = [
{path:'', redirectTo:'/home',pathMatch:'full'},
{ path:"home",component:Home},
{ path:"login",component:Login},
{ path: "forgot-password", component: ForgotPasswordComponent },
 { path: 'reset-password', component: ResetPassword },
 { path:"patient-dashboard",component:PatientDashboard },
 { path:"AI-powered",component:AiSymptomChecker},
 { path:"doctor-dashboard",component:DoctorHome},
 {path:"dashboard",component:Dashboard, canActivate: [AuthGuard],
children:[
{ path:"doctor",component:Doctor},
{ path:"patient",component:Patient},
{ path:"appointment",component:Appointment}, 
{ path:"profile",component:MyProfile},
{ path:"blood-donor",component:BloodDonor}
] 
}  
];

