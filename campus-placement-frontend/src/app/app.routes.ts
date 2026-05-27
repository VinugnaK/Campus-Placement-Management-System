import { Routes } from '@angular/router';
import { HomeComponent } from './components/home/home.component';
import { LoginComponent } from './components/login/login.component';

import { PanelistHomeComponent } from './components/panelist-home/panelist-home';
import { MyInterviewsComponent } from './components/my-interviews/my-interviews.component';
import { PanelistInterviewManagementComponent } from './components/panelist-interview-management/panelist-interview-management';

import { DriveList } from './features/drive/pages/drive-list/drive-list';
import { DriveSchedule } from './features/drive/pages/drive-schedule/drive-schedule';
import { DriveDetailsComponent } from './features/drive/pages/drive-details/drive-details';

import { EmployeeManagementComponent } from './components/employee-management/employee-management.component';
import { StudentManagementComponent } from './components/student-management/student-management';
import { StreamCourseManagementComponent } from './components/stream-course-management/stream-course-management';
import { JobManagementComponent } from './components/job-management/job-management';
import { CollegeManagementComponent } from './components/college-management/college-management';
import { TierRoundComponent } from './components/tier-round/tier-round.component';
import { DrivePComponent } from './components/drivep/drivep.component';
import { DriveDetailPComponent } from './components/drivedetailp/drive-detailp.component';

import { InterviewManagementComponent } from './components/interviewmanagement/interview-management.component';
import { ProfileComponent } from './components/profile/profile.component';
export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'profile', component: ProfileComponent },

  { path: 'home', component: HomeComponent },
  { path: 'panelist-home', component: PanelistHomeComponent },
  { path: 'my-interviews', component: MyInterviewsComponent },

  // Single panelist interview management page for both online + offline drives
  { path: 'panelist-interview-management', component: PanelistInterviewManagementComponent },
  { path: 'panelist-interview-management/:driveId', component: PanelistInterviewManagementComponent },
  

  { path: 'drives', component: DriveList },
  { path: 'drives/:id', component: DriveDetailsComponent },
  { path: 'drive/schedule', component: DriveSchedule },

  { path: 'employees', component: EmployeeManagementComponent },
  { path: 'students', component: StudentManagementComponent },
  { path: 'stream-course', component: StreamCourseManagementComponent },
  { path: 'job', component: JobManagementComponent },
  { path: 'colleges', component: CollegeManagementComponent },
   {
  path: 'tier-round',
  component: TierRoundComponent,
 
},
{
  path: 'drivep',
  component: DrivePComponent,

},
{
  path: 'drivep/:id',
  component: DriveDetailPComponent, },
{
    path: 'interview',
    component: InterviewManagementComponent
  },


  { path: '**', redirectTo: 'login' }
];
